package com.example.terpnotes.model

import android.content.Context
import android.content.SharedPreferences

class LocalUserData(context : Context) {
    private var preferences : SharedPreferences = context.getSharedPreferences("terpnotes_local_data", Context.MODE_PRIVATE)

    fun getUploadCount(email : String) : Int {
        if(email.isEmpty()) {
            return 0
        }

        return preferences.getInt("uploads_" + email, 0)
    }

    fun recordSuccessfulUpload(email : String, noteId : Int) {

        if(email.isEmpty() || noteId <= 0) {
            return
        }

        var key : String = "uploaded_" + email + "_" + noteId

        // prevent counting the same note twice
        if(preferences.getBoolean(key, false)) {
            return
        }

        var count : Int = getUploadCount(email)

        var editor : SharedPreferences.Editor = preferences.edit()
        editor.putBoolean(key, true)
        editor.putInt("uploads_" + email, count + 1)
        editor.apply()
    }

    fun getRating(email : String, noteId : Int) : Int {
        if(email.isEmpty()) {
            return 0
        }

        return preferences.getInt("rated_" + email + "_" + noteId, 0)
    }

    fun saveRating(email : String, noteId : Int, stars : Int) {
        if(email.isEmpty() || noteId <= 0) {
            return
        }

        var editor : SharedPreferences.Editor = preferences.edit()
        editor.putInt("rated_" + email + "_" + noteId, stars)
        editor.apply()
    }
}