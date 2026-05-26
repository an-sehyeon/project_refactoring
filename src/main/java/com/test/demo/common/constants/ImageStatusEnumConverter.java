package com.test.demo.common.constants;


import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ImageStatusEnumConverter extends GenericEnumConverter<ImageStatusEnum> {
    public ImageStatusEnumConverter() {
        super(ImageStatusEnum.class);
    }
}
