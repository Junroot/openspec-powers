package com.example.catalog.supplier;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        return SupplierResponse.from(supplierRepository.save(new Supplier(request.name(), request.contactEmail())));
    }

    @Transactional(readOnly = true)
    public SupplierResponse get(long id) {
        return supplierRepository.findById(id)
                .map(SupplierResponse::from)
                .orElseThrow(() -> new NotFoundException("Supplier", id));
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> list() {
        return supplierRepository.findAll().stream().map(SupplierResponse::from).toList();
    }
}
