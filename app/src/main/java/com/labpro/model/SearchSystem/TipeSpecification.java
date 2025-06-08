package com.labpro.model.SearchSystem;

import com.labpro.model.Pengiriman;
import com.labpro.model.Pengiriman.TipePengiriman;

public class TipeSpecification implements Specification<Pengiriman> {
     private final TipePengiriman tipe;

    public TipeSpecification(TipePengiriman tipe) {
        this.tipe = tipe;
    }

    @Override
    public boolean isSatisfiedBy(Pengiriman p) {
        return p.getTipe() == tipe;
    }
}
