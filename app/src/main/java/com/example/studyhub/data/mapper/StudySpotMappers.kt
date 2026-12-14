package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.StudySpotEntity
import com.example.studyhub.data.remote.dto.StudySpotDto

fun StudySpotDto.toEntity() = StudySpotEntity(
    studySpotId = studySpotId,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude,
    isFavourite = isFavourite
)