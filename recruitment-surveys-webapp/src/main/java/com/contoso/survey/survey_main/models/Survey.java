package com.contoso.survey.survey_main.models;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import com.azure.spring.data.cosmos.core.mapping.PartitionKey;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(value = JsonInclude.Include.NON_NULL, content= JsonInclude.Include.NON_EMPTY)
public class Survey {
    @Id
    private String id  = UUID.randomUUID().toString();
    @PartitionKey
    private String UserId;
    private String JobPosition;
    private String WorkingCurrently;
    private String CurrentJobCurrentCompany;
    private String MainResponsibilitiesCurrentJob;
    private String TimeWorkingCurrentCompany;
    private String WorkShiftsCurrentCompany;
    private String ReasonJobChange;
    private String CurrentSalary;
    private String AvailabilityStartWork;
    private String LastPositionPreviousCompany;
    private String WorkShiftsPreviousCompany;
    private String TimeWorkingPreviousCompany;
    private String ChangePositionPreviousCompany;
    private String SalaryAspiration;
    private String WorkedConsumerSales;
    private String AvailabilityWorkRotatingShifts;
    private String HighestStudies;
    private String StudyingCurrently;
    private String Studymodality;
    private String WhatStudyingCurrently;
    private String InPersonClassSchedule;
    private String ChannelSalesExperience;
    private String ClientsYouVisitDailyCurrentJob;
    private String AvailabilityTravel;
    private String VehicleWithDocumentation;
    private String ClientsYouVisitDailyLastJob;
    private String MachineOperatorCurrentJob;
    private String MachineOperatorFunctionsCurrentJob;
    private String WorkedCompaniesAndMainRoles;
    private String LastPositionCompany;
    private String LastActivities;
    private String BaseSalaryLastJob;
    private String LastPositionPreviousCompanyFunctions;
    private String SalaryLastCompany;
    private String LastJobFunctions;
    private Boolean answered;
    private String HaveChildren;
    private String AgeChildren;
    private String Height;
    private String Weight;
    private String ShirtSize;
    private String SizePants;
    private String HasRelativesWorkingAtContoso;
    private String HasWorkedAtContoso;
}