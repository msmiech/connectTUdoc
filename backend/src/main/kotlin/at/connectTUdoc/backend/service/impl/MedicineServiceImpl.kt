package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.MedicineRepository
import at.connectTUdoc.backend.dto.MedicineDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.service.MedicineService
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class MedicineServiceImpl : MedicineService {

    @Autowired
    private lateinit var medicineRepository: MedicineRepository

    @Autowired
    private lateinit var modelMapper: ModelMapper

    override fun getMedicineById(id: String): MedicineDTO =
        modelMapper.mapTo(medicineRepository.findById(id).orElseThrow { ResourceNotFoundException("Diese Medizin existiert nicht.") })
}
