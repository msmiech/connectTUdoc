package at.connectTUdoc.backend.utils

import org.modelmapper.ModelMapper

/**
 * This test class contains the general objects used by the test classes
 */
abstract class AbstractDTOTest {

    protected val modelMapper = ModelMapper()
}
