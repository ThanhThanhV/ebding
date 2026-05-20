package com.xdp.ebiddinglib.utils.enums;


import com.xdp.ebiddinglib.services.dto.ObjectChangeDto;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class ObjectDiff {
    private static final List<String> ignoreFields = List.of("modifiedDate");
    public static List<ObjectChangeDto> compare(Object oldVersion, Object currentVersion) {
        try {
            Javers javers = JaversBuilder.javers().build();
            Diff diff = javers.compare(oldVersion, currentVersion);
            if (diff.getChanges().isEmpty()) {
                return null;
            }
            return diff.getChanges().stream().filter(
                    item -> !ignoreFields.contains(String.valueOf(((ValueChange) item).getPropertyName()))
            ).map(item ->
                    ObjectChangeDto.builder()
                            .oldValue(String.valueOf(((ValueChange) item).getLeft()))
                            .newValue(String.valueOf(((ValueChange) item).getRight()))
                            .action(String.valueOf(((ValueChange) item).getChangeType()))
                            .fieldName(String.valueOf(((ValueChange) item).getPropertyName()))
                            .build()
            ).collect(Collectors.toList());
        } catch (Exception e) {
            return null;
        }
    }
}
