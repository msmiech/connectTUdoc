package at.connectTUdoc.backend.common.application

import org.modelmapper.ModelMapper

internal inline fun <reified T : Any> ModelMapper.mapTo(source: Any?): T = map(source, T::class.java)

// Not Array<T>::class.java: that is an array of Object, and ModelMapper would leave the elements as they are
internal inline fun <reified T : Any> ModelMapper.mapAll(source: List<*>): List<T> = map(source, emptyArray<T>().javaClass).asList()
