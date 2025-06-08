package com.labpro.model.SearchSystem;
import java.util.Collection;
import com.labpro.model.Pengiriman;



public interface ShipmentSearcher<T extends Pengiriman> {
    Collection<? extends T> search(Specification<T> specification);
}
