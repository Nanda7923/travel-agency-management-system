package com.tms.util;

import java.util.Optional;
import java.util.function.Function;
import com.tms.exception.ResourceNotFoundException;

public class LookupUtil {

    private LookupUtil() {}

    public static <T> T findActiveOrThrow(
            Long id,
            Function<Long, Optional<T>> finder,
            String resourceName) {

        return finder.apply(id).orElseThrow(() ->ResourceNotFoundException.of(resourceName, id));
    }
}