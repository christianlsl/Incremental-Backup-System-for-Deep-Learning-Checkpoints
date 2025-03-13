package org.chris.entity.sysParam;

import lombok.Data;

import java.util.List;

@Data
public class IgnoreParam {
    private String paramName;
    private List<IgnoreItem> ignoreParamList;
}
