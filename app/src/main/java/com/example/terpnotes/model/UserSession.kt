package com.example.terpnotes.model

import android.content.Context
import android.content.SharedPreferences

class UserSession(context : Context) {
    private var preferences : SharedPreferences = context.getSharedPreferences("terpnotes_session", Context.MODE_PRIVATE)

    fun saveEmail(email : String) {
        var editor : SharedPreferences.Editor = preferences.edit()
        editor.putString("email", email)
        editor.apply()
    }

    fun getEmail() : String {
        return preferences.getString("email", "") ?: ""
    }
}

