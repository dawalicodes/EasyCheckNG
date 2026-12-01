package com.dawalisoftwares.easycheck.adapters

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.widget.TooltipCompat
import androidx.camera.view.TransformExperimental
import androidx.core.graphics.toColorInt
import com.dawalisoftwares.easycheck.R
import com.dawalisoftwares.easycheck.database.ItemEntity
import com.dawalisoftwares.easycheck.databinding.ItemQuickActionsBinding
import com.dawalisoftwares.easycheck.interfaces.ItemClickListener

@TransformExperimental
class QuickActionAdapter(
    private val mContext: Context,
    tool: MutableList<ItemEntity>, private val actionClickListener: ItemClickListener
) : ArrayAdapter<ItemEntity>(mContext, R.layout.item_quick_actions, tool) {

    private fun isNightMode(): Boolean {
        val nightModeFlags = mContext.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val binding = if (convertView == null) {
            ItemQuickActionsBinding.inflate(
                LayoutInflater.from(mContext),
                parent,
                false
            )
        } else {
            convertView.tag as ItemQuickActionsBinding
        }

        val action = getItem(position)

        binding.root.tag = binding

        binding.actionIcon.setImageResource(
            action?.icon ?: R.drawable.baseline_account_balance_wallet_24
        )

        binding.actionTitle.text = action?.name ?: ""
        binding.actionDescription.text = action?.description ?: ""

        val isNight = isNightMode()

        val (cardColor, iconBackground, iconTint, strokeColor) = if (isNight) {
            when (position) {
                0 -> listOf(
                    "#2A2415", action?.iconBackgroundColor ?: "#3D3018", action?.iconColor ?: "#FFC107", "#42361E"
                ).map { it.toColorInt() }

                1 -> listOf(
                    "#182438", action?.iconBackgroundColor ?: "#1E304D", action?.iconColor ?: "#3B82F6", "#243652"
                ).map { it.toColorInt() }

                2 -> listOf(
                    "#172A20", action?.iconBackgroundColor ?: "#1D3A2C", action?.iconColor ?: "#10B981", "#224030"
                ).map { it.toColorInt() }

                3 -> listOf(
                    "#241E38", action?.iconBackgroundColor ?: "#332854", action?.iconColor ?: "#A855F7", "#362C54"
                ).map { it.toColorInt() }

                else -> listOf(
                    "#1E1E1E".toColorInt(),
                    "#2C2C2C".toColorInt(),
                    "#A855F7".toColorInt(),
                    "#2C2C2C".toColorInt()
                )
            }
        } else {
            when (position) {
                0 -> listOf(
                    "#FFFAEB", action?.iconBackgroundColor ?: "#F0ECFF", action?.iconColor ?: "#6741D9", "#F7EED7"
                ).map { it.toColorInt() }

                1 -> listOf(
                    "#EFF6FF", action?.iconBackgroundColor ?: "#F0ECFF", action?.iconColor ?: "#6741D9", "#DCEBFF"
                ).map { it.toColorInt() }

                2 -> listOf(
                    "#EDF9F2", action?.iconBackgroundColor ?: "#F0ECFF", action?.iconColor ?: "#6741D9", "#DDF3E6"
                ).map { it.toColorInt() }

                3 -> listOf(
                    "#F5F1FF", action?.iconBackgroundColor ?: "#F0ECFF", action?.iconColor ?: "#6741D9", "#EAE2FF"
                ).map { it.toColorInt() }

                else -> listOf(
                    Color.WHITE,
                    "#F0ECFF".toColorInt(),
                    "#6741D9".toColorInt(),
                    "#EAEAF2".toColorInt()
                )
            }
        }

        binding.actionCard.setCardBackgroundColor(cardColor)
        binding.actionCard.strokeColor = strokeColor
        binding.iconHolder.setCardBackgroundColor(iconBackground)
        binding.actionIcon.setColorFilter(iconTint)

        binding.root.setOnClickListener {
            action?.let { action -> actionClickListener.onItemClickListener(binding.actionCard, action.name, action.description, position) }
        }

        TooltipCompat.setTooltipText(
            binding.root,
            action?.description ?: ""
        )

        return binding.root
    }
}
