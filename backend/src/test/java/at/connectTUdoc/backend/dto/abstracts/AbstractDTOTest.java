package at.connectTUdoc.backend.dto.abstracts;

import org.modelmapper.ModelMapper;

/**
 * This test class contains the general objects used by the test classes
 */
public abstract class AbstractDTOTest {
    // could not autowire?
    protected final ModelMapper modelMapper = new ModelMapper();

}
