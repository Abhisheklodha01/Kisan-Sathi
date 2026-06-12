package com.kisansathi.service;

import com.kisansathi.filter.DynamicSpecification;
import com.kisansathi.filter.EntityFilterRegistry;
import com.kisansathi.wrapper.common.FieldFilter;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

@Service
public class FilterSearchService {

    public <T> List<T> search(
            JpaSpecificationExecutor<T> repository,
            List<FieldFilter> filters,
            EntityFilterRegistry registry) {
        List<FieldFilter> resolvedFilters = filters == null ? List.of() : filters;
        Specification<T> specification = DynamicSpecification.build(resolvedFilters, registry);
        return repository.findAll(specification);
    }
}
