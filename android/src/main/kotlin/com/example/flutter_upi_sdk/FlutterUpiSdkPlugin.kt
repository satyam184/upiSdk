package com.example.flutter_upi_sdk

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

class FlutterUpiSdkPlugin : FlutterPlugin, MethodChannel.MethodCallHandler, ActivityAware {
    private lateinit var channel: MethodChannel
    private var activity: Activity? = null
    private var resultCallback: MethodChannel.Result? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, "flutter_upi_sdk")
        channel.setMethodCallHandler(this)
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity

        binding.addActivityResultListener { requestCode, resultCode, data ->
            if (requestCode == 1001) {
                val response = data?.getStringExtra("response") ?: ""

                if (response.isEmpty()) {
                    // User cancelled or no response
                    resultCallback?.success(
                        mapOf(
                            "Status" to "FAILED",
                            "txnId" to "",
                            "txnRef" to "",
                            "ApprovalRefNo" to "",
                            "responseCode" to ""
                        )
                    )
                    resultCallback = null
                    return@addActivityResultListener true
                }

                val responseMap = parseUPIResponse(response)
                resultCallback?.success(responseMap)
                resultCallback = null
                true
            } else {
                false
            }
        }
    }

    override fun onDetachedFromActivity() { activity = null }
    override fun onDetachedFromActivityForConfigChanges() {}
    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        onAttachedToActivity(binding)
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "pay" -> {
                val upiId = call.argument<String>("upiId") ?: ""
                val name = call.argument<String>("name") ?: "Merchant"
                val amount = call.argument<String>("amount") ?: "1.00"
                val txnRef = call.argument<String>("txnRef") ?: "ORDER${System.currentTimeMillis()}"

                startUPIPayment(upiId, name, amount, txnRef, result)
            }
            else -> result.notImplemented()
        }
    }

    private fun startUPIPayment(
        upiId: String,
        name: String,
        amount: String,
        txnRef: String,
        result: MethodChannel.Result
    ) {
        val uri = ("upi://pay?pa=$upiId&pn=$name&mc=0000" +
                "&tr=$txnRef" +
                "&tn=Payment" +
                "&am=$amount&cu=INR").toUri()

        val intent = Intent(Intent.ACTION_VIEW, uri)
        val pm: PackageManager = activity!!.packageManager
        val appsList = pm.queryIntentActivities(intent, 0)

        if (appsList.isEmpty()) {
            result.error("NO_UPI_APP", "No UPI app found", null)
            return
        }

        resultCallback = result
        val chooser = Intent.createChooser(intent, "Pay with")
        activity?.startActivityForResult(chooser, 1001)
    }

    private fun parseUPIResponse(response: String): Map<String, String?> {
        val data = mutableMapOf<String, String?>()

        response.split("&").forEach { part ->
            val keyValue = part.split("=")
            if (keyValue.size >= 2) {
                data[keyValue[0]] = keyValue[1]
            } else if (keyValue.size == 1) {
                data[keyValue[0]] = ""
            }
        }

        return mapOf(
            "Status" to (data["Status"] ?: data["status"] ?: ""),
            "txnId" to (data["txnId"] ?: ""),
            "txnRef" to (data["txnRef"] ?: data["txnRefId"] ?: ""),
            "ApprovalRefNo" to (data["ApprovalRefNo"] ?: data["ApprovalRefNumber"] ?: ""),
            "responseCode" to (data["responseCode"] ?: ""),
            "rawResponse" to response
        )
    }
}
