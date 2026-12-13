package com.feko.generictabletoprpg.shared.features.encounter

import com.feko.generictabletoprpg.shared.common.data.local.GenericTabletopRpgDatabase
import com.feko.generictabletoprpg.shared.features.encounter.ui.EncounterListViewModel
import com.feko.generictabletoprpg.shared.features.encounter.ui.EncounterViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val encounterModule = module {
    single<InitiativeEntryDao> { get<GenericTabletopRpgDatabase>().initiativeEntryDao() }
    single<EncounterDao> { get<GenericTabletopRpgDatabase>().encounterDao() }
    viewModelOf(::EncounterListViewModel)
    viewModel { params -> EncounterViewModel(params.get(), get()) }
}