import 'package:flutter/services.dart';

class FlutterUpiSdk {
  static const MethodChannel _channel = MethodChannel("flutter_upi_sdk");

  static Future<Map<String, dynamic>?> pay({
    required String upiId,
    required String name,
    required String amount,
    required String txnRef,
  }) async {
    final result = await _channel.invokeMethod<Map<dynamic, dynamic>>("pay", {
      "upiId": upiId,
      "name": name,
      "amount": amount,
      "txnRef": txnRef,
    });
    return result?.map((key, value) => MapEntry(key.toString(), value));
  }
}
