package com.mob.veripharm

// ScannerActivity.kt
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.integration.android.IntentIntegrator
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScannerActivity : AppCompatActivity() {

    private var token: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanner)

        token = intent.getStringExtra("token")

        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        integrator.setPrompt("Scan QR Code")
        integrator.setCameraId(0)
        integrator.initiateScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null && result.contents != null) {
            val qrCode = result.contents

            RetrofitClient.instance.verifyCode(qrCode, "Token $token")
                .enqueue(object : Callback<VerificationResponse> {
                    override fun onResponse(call: Call<VerificationResponse>, response: Response<VerificationResponse>) {
                        if (response.isSuccessful) {
                            val msg = response.body()?.message ?: "No message"
                            findViewById<TextView>(R.id.resultText).text = msg
                        } else {
                            Toast.makeText(this@ScannerActivity, "Verification failed", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<VerificationResponse>, t: Throwable) {
                        Toast.makeText(this@ScannerActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })

        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }
}
