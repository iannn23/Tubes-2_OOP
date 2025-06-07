package com.labpro.model.SearchSystem;
import com.labpro.model.Pengiriman;
import com.labpro.model.Status;

public class StatusSpecification implements Specification<Pengiriman> {
     private final Status status;

    public StatusSpecification(Status status) {
        this.status = status;
    }

    @Override
    public boolean isSatisfiedBy(Pengiriman p) {
        return p.getStatus().toString() == status.toString();
    }
}
