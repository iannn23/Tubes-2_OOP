package com.labpro.model.SearchSystem;

import java.util.Collection;
import java.util.stream.Collectors;

import com.labpro.model.Pengiriman;

public class MainSearcher implements ShipmentSearcher<Pengiriman> {
    private final Collection<Pengiriman> pengirimanList;

    public MainSearcher(Collection<Pengiriman> pengirimanList) {
        this.pengirimanList = pengirimanList;
    }

    @Override
    public Collection<Pengiriman> search(Specification<Pengiriman> spec) {
        return pengirimanList.stream()
                .filter(spec::isSatisfiedBy)
                .collect(Collectors.toList());
    }
    
}
