package at.connectTUdoc.backend.helper

import org.springframework.security.core.context.SecurityContextHolder

/** The ID that Firebase gives the user who is logged in. */
fun currentUid(): String = SecurityContextHolder.getContext().authentication!!.name
