package com.example.karflex.data.client

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley

class VolleyClient private constructor(context: Context) {

    private val requestQueue: RequestQueue by lazy {
        Volley.newRequestQueue(context.applicationContext)
    }

    fun <T> addToRequestQueue(req: Request<T>) {
        requestQueue.add(req)
    }

    companion object {
        const val BASE_URL = "https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/08489b2ff76e1356a6df38d09948716628024195/karflex.json"

        @Volatile
        private var INSTANCE: VolleyClient? = null

        fun getInstance(context: Context): VolleyClient =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: VolleyClient(context).also { INSTANCE = it }
            }
    }
}
