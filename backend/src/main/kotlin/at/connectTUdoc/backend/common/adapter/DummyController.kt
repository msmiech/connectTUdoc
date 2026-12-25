package at.connectTUdoc.backend.common.adapter

import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/dummy")
@CrossOrigin
class DummyController {

    @GetMapping
    fun dummy() = "Hello World!"
}
