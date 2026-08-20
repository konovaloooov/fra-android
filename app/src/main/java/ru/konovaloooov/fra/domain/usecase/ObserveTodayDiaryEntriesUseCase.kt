package ru.konovaloooov.fra.domain.usecase

import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import ru.konovaloooov.fra.domain.model.DiaryEntry
import ru.konovaloooov.fra.domain.repository.DiaryRepository
import javax.inject.Inject

class ObserveTodayDiaryEntriesUseCase @Inject constructor(
    private val repository: DiaryRepository,
) {
    operator fun invoke(): Flow<List<DiaryEntry>> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfToday = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val startOfTomorrow = calendar.timeInMillis

        return repository.observeEntriesBetween(
            startInclusive = startOfToday,
            endExclusive = startOfTomorrow,
        )
    }
}
