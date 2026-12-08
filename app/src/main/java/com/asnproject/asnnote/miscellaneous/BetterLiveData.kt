package com.asnproject.asnnote.miscellaneous

import androidx.lifecycle.MutableLiveData

class BetterLiveData<T>(value: T) : MutableLiveData<T>(value) {

    override fun getValue(): T {
        return requireNotNull(super.getValue())
    }
}
