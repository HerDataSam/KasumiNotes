package com.github.malitsplus.shizurunotes.ui.content

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.Content
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.db.MasterContent
import kotlin.concurrent.thread

class ContentViewModel : ViewModel() {

    val content = MutableLiveData<Content>()
    var filter = 0
    private var isLoading = false

    fun load(page: ContentPage, id: Int) {
        if (isLoading || content.value != null) return
        isLoading = true
        thread(start = true) {
            content.postValue(MasterContent().getContent(page, id))
        }
    }
}
