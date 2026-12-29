import json
import os
import sys
import unittest
from decimal import Decimal
from unittest.mock import MagicMock, patch

# Se reemplaza boto3 para que las pruebas no necesiten una cuenta de AWS.
sys.modules["boto3"] = MagicMock()
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import lambda_function  # noqa: E402

ITEM = {
    "collateralassetadministrationid": "CAA-0001",
    "valuationid": "VAL-0001",
    "valuationAmount": Decimal("350000"),
    "currency": "PEN",
}


def evento(asset_id="CAA-0001", valuation_id="VAL-0001"):
    return {
        "pathParameters": {
            "collateralassetadministrationid": asset_id,
            "valuationid": valuation_id,
        }
    }


class LambdaHandlerTest(unittest.TestCase):
    def setUp(self):
        self.table = MagicMock()
        parche = patch.object(lambda_function, "table", self.table)
        parche.start()
        self.addCleanup(parche.stop)

    def test_devuelve_200_si_la_valuacion_existe(self):
        self.table.get_item.return_value = {"Item": ITEM}
        respuesta = lambda_function.lambda_handler(evento(), None)
        self.assertEqual(respuesta["statusCode"], 200)
        self.assertEqual(json.loads(respuesta["body"])["valuationAmount"], 350000)
        self.table.get_item.assert_called_once_with(
            Key={
                "collateralassetadministrationid": "CAA-0001",
                "valuationid": "VAL-0001",
            }
        )

    def test_devuelve_404_si_la_valuacion_no_existe(self):
        self.table.get_item.return_value = {}
        respuesta = lambda_function.lambda_handler(evento(valuation_id="VAL-9999"), None)
        self.assertEqual(respuesta["statusCode"], 404)

    def test_devuelve_400_si_faltan_parametros(self):
        respuesta = lambda_function.lambda_handler({"pathParameters": None}, None)
        self.assertEqual(respuesta["statusCode"], 400)
        self.table.get_item.assert_not_called()

    def test_devuelve_500_sin_mostrar_el_error_interno(self):
        self.table.get_item.side_effect = RuntimeError("detalle interno")
        respuesta = lambda_function.lambda_handler(evento(), None)
        self.assertEqual(respuesta["statusCode"], 500)
        self.assertNotIn("detalle interno", respuesta["body"])


if __name__ == "__main__":
    unittest.main()