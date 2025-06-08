package com.labpro.model.SearchSystem;
import com.labpro.model.Pengiriman;


public class KeywordSpecification implements Specification<Pengiriman> {
    private final String keyword;

    public KeywordSpecification(String keyword) {
        this.keyword = keyword.toLowerCase();
    }

    @Override
    public boolean isSatisfiedBy(Pengiriman p) {
        return (p.getNoResi() != null && p.getNoResi().toLowerCase().contains(keyword)) ||
                (p.getId() != null && p.getId().toLowerCase().contains(keyword)) ||
                (p.getTujuan() != null && p.getTujuan().toLowerCase().contains(keyword)) ||
                (p.getNamaPengirim() != null && p.getNamaPengirim().toLowerCase().contains(keyword)) ||
                (p.getNamaPenerima() != null && p.getNamaPenerima().toLowerCase().contains(keyword));
    }
}
