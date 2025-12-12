package com.leasinggateway.dto.primecord;

public record LeasingObject(
        Integer leasingobjectnumber,
        String typepl,
        Integer year,
        Double rrc,
        String propulsionsystem,
        Integer power,
        Integer capacity,
        String category,
        Integer maxmassdec,
        Integer placescount,
        Boolean taxi,
        Boolean expressdeliveryts,
        Boolean testdrive,
        Boolean komrent,
        Boolean rentcar,
        Boolean constructionuse,
        Boolean dangerouscargo,
        Boolean learncarts,
        Boolean routetaxits,
        Boolean traileruse,
        Double gpsprice,
        Integer type,
        String brand,
        String model
) {}
