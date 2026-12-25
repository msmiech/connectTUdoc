package at.connectTUdoc.backend.medicine.application

import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.common.application.mapTo
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service

@Service
class MedicineServiceImpl(
    private val medicineRepository: MedicineRepository,
    private val modelMapper: ModelMapper
) : MedicineService {

    override fun getMedicineById(id: String): MedicineDTO =
        modelMapper.mapTo(medicineRepository.findById(id).orElseThrow { ResourceNotFoundException("Diese Medizin existiert nicht.") })
}
