package com.xdp.bsrlib.utils.enums;


import com.xdp.bsrlib.dto.ObjectChangeDto;
import com.xdp.lib.utils.Loggable;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.redisson.misc.Hash;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class ObjectDiff  implements Loggable {
    private static List<String> ignoreFields = List.of("modifiedDate");
    public static List<ObjectChangeDto> compare(Object oldVersion, Object currentVersion) {
        try {
            Javers javers = JaversBuilder.javers().build();
            Diff diff = javers.compare(oldVersion, currentVersion);
            if (diff.getChanges().size() == 0) {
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
