package com.saumrit.myfirstaiapp.model;

public record  LeavePolicyDTO (
        String hrName,
        Integer totalLeaves,
        Integer carryOverLeave,
        Integer maternityLeave,
        Integer paternityLeave,
        Integer nationalHoliday
){};
