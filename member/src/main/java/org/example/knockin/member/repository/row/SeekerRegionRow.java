package org.example.knockin.member.repository.row;

import java.util.Objects;
import java.util.stream.Stream;

public record SeekerRegionRow(
        Long regionId,
        String regionName,
        String parentRegionName,
        String grandParentRegionName
) {
    public String fullName() {
        return Stream.of(grandParentRegionName, parentRegionName, regionName)
                .filter(Objects::nonNull)
                .reduce((left, right) -> left + " " + right)
                .orElse("");
    }
}
