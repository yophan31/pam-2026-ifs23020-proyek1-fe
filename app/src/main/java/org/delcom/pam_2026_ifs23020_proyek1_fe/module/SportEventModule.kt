package org.delcom.pam_2026_ifs23020_proyek1_fe.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.service.ISportEventAppContainer
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.service.ISportEventRepository
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.service.SportEventAppContainer

@Module
@InstallIn(SingletonComponent::class)
object SportEventModule {

    @Provides
    fun provideSportEventContainer(): ISportEventAppContainer {
        return SportEventAppContainer()
    }

    @Provides
    fun provideSportEventRepository(container: ISportEventAppContainer): ISportEventRepository {
        return container.repository
    }
}
