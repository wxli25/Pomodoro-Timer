package com.pomodoro.timer.data.repository

import com.pomodoro.timer.data.local.TagDao
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.data.model.toEntity
import com.pomodoro.timer.data.model.toTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TagRepository(private val tagDao: TagDao) {

    fun getAllTags(): Flow<List<Tag>> = tagDao.getAllTags().map { list ->
        list.map { it.toTag() }
    }

    suspend fun getTagById(id: Long): Tag? = tagDao.getTagById(id)?.toTag()

    suspend fun insertTag(tag: Tag): Long = tagDao.insertTag(tag.toEntity())

    suspend fun insertTags(tags: List<Tag>) = tagDao.insertTags(tags.map { it.toEntity() })

    suspend fun updateTag(tag: Tag) = tagDao.updateTag(tag.toEntity())

    suspend fun deleteTag(tag: Tag) = tagDao.deleteTag(tag.toEntity())

    suspend fun deleteTagById(id: Long) = tagDao.deleteTagById(id)

    suspend fun getCount(): Int = tagDao.getCount()
}
