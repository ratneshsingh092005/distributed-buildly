package com.ratnesh.distributedbuildly.commonlib.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ProjectPermission {
    VIEW,
    EDIT,
    DELETE,
    MANAGE_MEMBERS,
    VIEW_MEMBERS;


}
