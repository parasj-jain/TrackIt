package com.paras.trackit.core.persistence

interface SharedPref {

    fun getString(key: String, defVal: String? = null) : String?
    fun getInt(key: String, defVal: Int? = null) : Int
    fun getBoolean(key: String, defVal: Boolean? = null) : Boolean
    fun getLong(key: String, defVal: Long? = null) : Long

    fun putString(key: String, value: String)
    fun putInt(key: String, value: Int)
    fun putBoolean(key: String, value: Boolean)
    fun putLong(key: String, value: Long)

    fun removeKey(key: String)
}