package com.paras.trackit.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.trackit.R
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.core.util.TestValues
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.getDisplayNameResId
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState

@Composable
fun PaymentMethodCard(
    state: PaymentMethodState,
    onClick: ((String) -> Unit)? = null
) {
    val cardTitle = when (state.type) {
        PaymentMethodType.CreditCard,
        PaymentMethodType.DebitCard -> state.cardDetails.cardNickName.text.ifEmpty {
            stringResource(
                R.string.card_holder_name
            )
        }

        PaymentMethodType.BankAccount -> state.bankAccountDetails.accountNickName.text.ifEmpty {
            stringResource(
                R.string.bank_account_name
            )
        }

        PaymentMethodType.Upi -> state.upiDetails.upiProvider.text.ifEmpty { stringResource(R.string.upi_provider_name) }
        PaymentMethodType.Wallet -> state.walletDetails.walletProvider.text.ifEmpty {
            stringResource(
                R.string.wallet_provider_name
            )
        }

        PaymentMethodType.Cash -> stringResource(R.string.cash_type)
    }

    val cardSubtitle = when (state.type) {
        PaymentMethodType.CreditCard,
        PaymentMethodType.DebitCard -> {
            stringResource(
                R.string.credit_card_number_display_value,
                state.cardDetails.cardNumber.text
                    .takeIf { it.isNotEmpty() }
                    ?: stringResource(R.string.credit_card_empty_suffix))
        }

        PaymentMethodType.BankAccount -> {
            stringResource(
                R.string.bank_account_number_display_value,
                state.bankAccountDetails.accountNumber.text
                    .takeIf { it.isNotEmpty() }
                    ?: stringResource(R.string.bank_account_number_empty_suffix))
        }

        PaymentMethodType.Upi -> {
            state.upiDetails.upiId.text.ifEmpty { TestValues.TEST_UPI_ID }
        }

        PaymentMethodType.Wallet -> {
            EMPTY
        }

        PaymentMethodType.Cash -> {
            EMPTY
        }
    }

    val iconResId = when (state.type) {
        PaymentMethodType.CreditCard,
        PaymentMethodType.DebitCard -> R.drawable.ic_card

        PaymentMethodType.Upi -> R.drawable.ic_upi
        PaymentMethodType.Wallet -> R.drawable.ic_wallet
        PaymentMethodType.BankAccount -> R.drawable.ic_bank_account
        else -> R.drawable.ic_cash
    }

    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .click(onClick != null, onClick = {
                    onClick?.invoke(state.id)
                })
                .padding(20.dp)
        ) {
            // Decorative background glow
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.BottomEnd)
                    .background(
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.08f),
                        shape = CircleShape
                    )
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = stringResource(state.type.getDisplayNameResId()),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(iconResId),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = cardTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    if (cardSubtitle.isNotEmpty()) {
                        Text(
                            text = cardSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentMethodDetailsPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PaymentMethodCard(
            state = PaymentMethodState(
                id = "1",
                type = PaymentMethodType.CreditCard,
                cardDetails = CardPaymentMethodDomainModel(
                    cardNickName = InputFieldState(text = "HDFC Credit Card"),
                    cardNumber = InputFieldState(text = "1234")
                )
            ),
            onClick = {}
        )
        PaymentMethodCard(
            state = PaymentMethodState(
                id = "2",
                type = PaymentMethodType.BankAccount,
                bankAccountDetails = BankAccountPaymentMethodDomainModel(
                    accountNickName = InputFieldState(text = "Axis Savings A/C"),
                    accountNumber = InputFieldState(text = "123456")
                )
            ),
            onClick = {}
        )
        PaymentMethodCard(
            state = PaymentMethodState(
                id = "3",
                type = PaymentMethodType.Upi,
                upiDetails = UPIPaymentMethodDomainModel(
                    upiId = InputFieldState(text = "user@okaxis"),
                    upiProvider = InputFieldState(text = "Google Pay")
                )
            ),
            onClick = {}
        )
        PaymentMethodCard(
            state = PaymentMethodState(
                id = "4",
                type = PaymentMethodType.Wallet,
                walletDetails = WalletPaymentMethodDomainModel(
                    walletProvider = InputFieldState(text = "Amazon")
                )
            ),
            onClick = {}
        )
        PaymentMethodCard(
            state = PaymentMethodState(
                id = "5",
                type = PaymentMethodType.Cash
            ),
            onClick = {}
        )
    }
}