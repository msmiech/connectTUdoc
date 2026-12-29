package at.connectTUdoc.backend.chat.application

import at.connectTUdoc.backend.common.application.ResourceNotFoundException

/** A file to download does not exist. */
class MyFileNotFoundException(message: String) : ResourceNotFoundException(message)
