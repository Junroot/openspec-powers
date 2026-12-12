package com.example.catalog.supplier

import com.example.catalog.common.web.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SupplierService(private val supplierRepository: SupplierRepository) {

    @Transactional
    fun create(request: SupplierRequest): SupplierResponse {
        require(!supplierRepository.existsByName(request.name)) {
            "A supplier named ${request.name} already exists"
        }
        return SupplierResponse.from(supplierRepository.save(Supplier(request.name, request.contactEmail)))
    }

    @Transactional(readOnly = true)
    fun get(id: Long): SupplierResponse =
        supplierRepository.findById(id)
            .map(SupplierResponse::from)
            .orElseThrow { NotFoundException("Supplier", id) }
}
