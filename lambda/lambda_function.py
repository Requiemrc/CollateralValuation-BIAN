import json
import os
from decimal import Decimal
import boto3

TABLE_NAME = os.environ.get("TABLE_NAME", "CollateralAssetAdministration_Valuation")
table = boto3.resource("dynamodb").Table(TABLE_NAME)

def _json_default(o):
    if isinstance(o, Decimal):
        return int(o) if o % 1 == 0 else float(o)
    raise TypeError

def _response(status, body):
    return {
        "statusCode": status,
        "headers": {"Content-Type": "application/json"},
        "body": json.dumps(body, default=_json_default, ensure_ascii=False),
    }

def lambda_handler(event, context):
    params = event.get("pathParameters") or {}
    asset_id = params.get("collateralassetadministrationid")
    valuation_id = params.get("valuationid")

    if not asset_id or not valuation_id:
        return _response(400, {"message": "Faltan parámetros en la ruta"})

    try:
        result = table.get_item(Key={
            "collateralassetadministrationid": asset_id,
            "valuationid": valuation_id,
        })
    except Exception as e:
        print(f"Error DynamoDB: {e}")
        return _response(500, {"message": "Error interno del servidor"})

    item = result.get("Item")
    if not item:
        return _response(404, {"message": "Valuation no encontrada"})

    return _response(200, item)