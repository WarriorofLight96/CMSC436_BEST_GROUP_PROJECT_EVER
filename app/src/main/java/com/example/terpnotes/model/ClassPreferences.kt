package com.example.terpnotes.model

import android.content.Context
import android.content.SharedPreferences

class ClassPreferences {
    private var preferences : SharedPreferences

    constructor(context : Context) {
        preferences = context.getSharedPreferences(context.packageName + "_preferences", Context.MODE_PRIVATE)
    }

    fun getClasses( ) : ArrayList<String> {
        var saved : String = preferences.getString(PREFERENCE_CLASSES, "CMSC424,CMSC436,CMSC451") ?: ""

        var classes : ArrayList<String> = ArrayList<String>( )

        if(saved.isNotEmpty() ) {
            var parts : List<String> = saved.split( "," )

            for( code in parts ) {
                classes.add(code)
            }
        }
        return classes
    }

    fun addClass( code : String ) {
        var classes : ArrayList<String> = getClasses()
        if(!classes.contains( code )) {
            classes.add(code)
            saveClasses( classes)
        }
    }

    fun removeClass( code : String ) {
        var classes : ArrayList<String> = getClasses()
        classes.remove( code )
        saveClasses( classes )
    }

    private fun saveClasses( classes : ArrayList<String> ) {
        var saved : String = classes.joinToString( "," )
        var editor : SharedPreferences.Editor = preferences.edit()
        editor.putString(PREFERENCE_CLASSES, saved)
        editor.commit()
    }

    fun getUploadCount( ) : Int {
        return preferences.getInt(PREFERENCE_UPLOAD_COUNT, 0)
    }

    fun recordSuccessfulUpload( ) {
        var count : Int = getUploadCount()
        count++

        var editor : SharedPreferences.Editor = preferences.edit()

        editor.putInt(PREFERENCE_UPLOAD_COUNT, count)
        editor.commit()
    }

    companion object {
        const val PREFERENCE_CLASSES : String = "SELECTED_CLASSES"
        const val PREFERENCE_UPLOAD_COUNT : String = "UPLOAD_COUNT"
    }
}
