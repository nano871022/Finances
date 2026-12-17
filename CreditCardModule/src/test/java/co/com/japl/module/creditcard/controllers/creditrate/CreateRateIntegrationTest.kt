package co.com.japl.module.creditcard.controllers.creditrate

import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.module.creditcard.controllers.creditrate.forms.CreateRateViewModel
import co.com.japl.ui.testutil.FakeTaxPort
import co.com.japl.ui.testutil.MainDispatcherRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreateRateIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val creditCardSvc = object : ICreditCardPort {
        override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = null
        override fun getAll(): List<CreditCardDTO> = emptyList()
        override fun delete(id: Int): Boolean = false
        override fun create(dto: CreditCardDTO): Int = 1
        override fun update(dto: CreditCardDTO): Boolean = false
    }

    @Test
    fun validate_whenValidFields_thenSaveIsEnabled() {
        val taxPort = FakeTaxPort(createReturns = true)

        val viewModel = CreateRateViewModel(
            codeCreditCard = 1,
            codeCreditRate = null,
            creditRateSvc = taxPort,
            creditCardSvc = creditCardSvc,
            navCompiler = null
        )

        viewModel.creditCard.value = "1"
        viewModel.creditCardKind.value = KindInterestRateEnum.CREDIT_CARD.getCode().toString()
        viewModel.month.value = "1"
        viewModel.year.value = "2026"
        viewModel.rate.value = "15.0"
        viewModel.creditRateKind.value = KindOfTaxEnum.ANUAL_EFFECTIVE.getName()
        viewModel.status.value = true

        viewModel.validate()

        assertTrue(viewModel.save)
        assertFalse(viewModel.creditCardError.value)
        assertFalse(viewModel.rateError.value)
    }

    @Test
    fun validate_whenInvalidFields_thenSaveIsDisabledAndLoaderCanStop() {
        val taxPort = FakeTaxPort(createReturns = true)

        val viewModel = CreateRateViewModel(
            codeCreditCard = 1,
            codeCreditRate = null,
            creditRateSvc = taxPort,
            creditCardSvc = creditCardSvc,
            navCompiler = null
        )

        viewModel.creditCard.value = ""
        viewModel.creditCardKind.value = ""
        viewModel.month.value = ""
        viewModel.year.value = ""
        viewModel.rate.value = ""
        viewModel.creditRateKind.value = ""
        viewModel.status.value = true
        viewModel.loader.value = false

        viewModel.validate()

        assertFalse(viewModel.save)
        assertFalse(viewModel.loader.value)
    }
}
