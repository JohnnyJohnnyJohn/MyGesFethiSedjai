package com.example.mygesfethisedjai.mapper

import com.example.mygesfethisedjai.domain.model.*
import com.example.mygesfethisedjai.remote.dto.*
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

private fun extractPhotoUrl(
    links: List<LinkDto>?,
    embedded: Map<String, LinkDto>?
): String? {
    val fromList = links?.firstOrNull { it.rel.equals("photo", ignoreCase = true) }?.href
    if (!fromList.isNullOrBlank()) return fromList

    val fromEmbedded = embedded
        ?.get("photo")
        ?.href

    return fromEmbedded
}

fun ProfileDto.toDomain(): Profile {
    val photoUrl = embeddedLinks?.get("photo")?.href
    val ec = emergency_contact
    val emergency = ec?.let {
        EmergencyContact(
            firstname = it.firstname,
            name = it.name,
            telephone = it.telephone,
            mobile = it.mobile,
            workPhone = it.work_phone
        )
    }
    return Profile(
        uid = uid?.toString().orEmpty(),
        studentId = student_id,
        ine = ine,
        civility = civility,
        firstName = firstname.orEmpty(),
        lastName = name.orEmpty(),
        maidenName = maiden_name,
        birthdayMs = birthday,
        birthplace = birthplace,
        birthCountry = birth_country,
        address1 = address1,
        address2 = address2,
        city = city,
        zipcode = zipcode,
        country = country,
        telephone = telephone,
        mobile = mobile,
        email = email.orEmpty(),
        nationality = nationality,
        personalMail = personal_mail,
        mailing = mailing,
        emergencyContact = emergency,
        photoUrl = photoUrl
    )
}

fun AgendaItemDto.toDomain(): AgendaItem {
    val zoneId = ZoneId.systemDefault()
    val start = startDateMs?.let { Instant.ofEpochMilli(it).atZone(zoneId) } ?: ZonedDateTime.now()
    val end = endDateMs?.let { Instant.ofEpochMilli(it).atZone(zoneId) } ?: ZonedDateTime.now()
    val firstRoom = rooms?.firstOrNull()

    return AgendaItem(
        type = type,
        modality = modality,
        startDate = start,
        endDate = end,
        name = name.orEmpty(),
        roomName = firstRoom?.name,
        campus = firstRoom?.campus,
        teacher = teacher,
        trimester = discipline?.trimester
    )
}

fun NewsItemDto.toDomain(): NewsItem {
    val photoUrl = extractPhotoUrl(links, embeddedLinks)
    val articleUrl = links?.firstOrNull { it.rel.equals("url", ignoreCase = true) }?.href
    return NewsItem(
        id = neId?.toString(),
        title = title,
        author = author,
        summary = summary,
        content = text,
        dateMs = date,
        updateDateMs = update_date,
        imageUrl = photoUrl,
        articleUrl = articleUrl
    )
}

fun BannerItemDto.toDomain(): BannerItem {
    val imageUrl = links?.firstOrNull { it.rel.equals("photo", ignoreCase = true) }?.href ?: image
    return BannerItem(
        title = title,
        imageUrl = imageUrl,
        link = url
    )
}

fun GradeItemDto.toDomain(): GradeItem {
    val teacherParts = listOfNotNull(
        teacher_civility?.takeIf { it.isNotBlank() },
        teacher_last_name?.takeIf { it.isNotBlank() }
    )
    val teacherDisplay = teacherParts.joinToString(" ").takeIf { it.isNotBlank() }
    val gradesList = grades.orEmpty()
    return GradeItem(
        id = rcId?.toString().orEmpty(),
        courseName = course,
        teacherDisplay = teacherDisplay,
        coefficient = coef ?: ects,
        ects = ects ?: coef,
        cc1 = gradesList.getOrNull(0),
        cc2 = gradesList.getOrNull(1),
        exam = exam,
        average = average,
        letterMark = letter_mark,
        trimesterName = trimester_name,
        absences = absences ?: 0,
        lates = lates ?: 0,
        ccaverage = ccaverage
    )
}

fun AbsenceItemDto.toDomain(): AbsenceItem {
    return AbsenceItem(
        id = id.orEmpty(),
        courseName = courseName,
        date = date,
        justified = justified
    )
}

fun CourseItemDto.toDomain(): CourseItem {
    return CourseItem(
        id = rcId?.toString().orEmpty(),
        name = name,
        teacherName = teacher,
        trimester = trimester,
        year = year,
        coef = coef ?: 0.0,
        ects = ects ?: 0.0,
        hasDocuments = has_documents ?: false,
        hasGrades = has_grades ?: false,
        nbStudents = nb_students ?: 0,
        studentGroupName = student_group_name,
        rcId = rcId
    )
}

fun ClassItemDto.toDomain(): ClassItem {
    return ClassItem(
        puid = puid.orEmpty(),
        name = name,
        year = year
    )
}

fun StudentSummaryDto.toDomain(): StudentSummary {
    val photoUrl = extractPhotoUrl(links, embeddedLinks)
    return StudentSummary(
        id = id.orEmpty(),
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        email = email.orEmpty(),
        photoUrl = photoUrl
    )
}

fun StudentDetailsDto.toDomain(): StudentDetails {
    val photoUrl = extractPhotoUrl(links, embeddedLinks)
    return StudentDetails(
        id = id.orEmpty(),
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        email = email.orEmpty(),
        photoUrl = photoUrl
    )
}

