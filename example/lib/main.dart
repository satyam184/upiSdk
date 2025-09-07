import 'package:flutter/material.dart';
import 'dart:async';

import 'package:flutter/services.dart';
import 'package:flutter_upi_sdk/flutter_upi_sdk.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('UPI SDK Example')),
        body: Center(
          child: ElevatedButton(
            onPressed: () async {
              try {
                final response = await FlutterUpiSdk.pay(
                  upiId: "test@upi",
                  name: "Demo Seller",
                  amount: "1.00",
                  txnRef: "TEST123",
                );

                debugPrint("UPI Result: $response");
              } catch (e) {
                debugPrint("Error: $e");
              }
            },
            child: const Text("Pay ₹1"),
          ),
        ),
      ),
    );
  }
}
