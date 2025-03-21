package com.xdp.import_excel;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ValidateImportExcel<T> {
    List<T> validList;
    List<T> inValidList;
    Boolean valid;
}
