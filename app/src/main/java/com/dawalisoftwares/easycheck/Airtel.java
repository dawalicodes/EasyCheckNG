package com.dawalisoftwares.easycheck;

import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dawalisoftwares.easycheck.fragments.BankAirtimeReveal;
import com.dawalisoftwares.easycheck.fragments.PrivateNumberReveal;
import com.dawalisoftwares.easycheck.interfaces.Network;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.jetbrains.annotations.NotNull;

public class Airtel implements Network {
    private final Context context;

    public Airtel(Context context) {
        this.context = context;
    }

    @Override
    public void checkAirtimeBalance(Sim sim, Bundle bundle) {
        placeCall(sim,Uri.fromParts("tel","*310#",null));
    }

    @Override
    public void checkDataBalance(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*323#",null);
        placeCall(sim,uri);
    }

    @Override
    public void checkPhoneNumber(Sim sim, Bundle bundle) {
        if (!INFO.isActivityValid(context)) return;
        new MaterialAlertDialogBuilder(context).setMessage("First select \"Manage my account\" then select \"My Number\"")
                .setTitle("Tips")
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        selfService(sim,bundle);
                    }
                }).setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                }).create().show();
    }

    @Override
    public void checkTariffPlan(Sim sim, Bundle bundle) {
        if (!INFO.isActivityValid(context)) return;
        new MaterialAlertDialogBuilder(context).setMessage("First select \"Manage My Account\" then select \"My Tariff Plan\"")
                .setTitle("Tips")
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        selfService(sim,bundle);
                    }
                }).setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                }).create().show();
    }

    @Override
    public void buyData(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*312#",null);
        placeCall(sim,uri);
    }

    @Override
    public void loadAirtime(@org.jetbrains.annotations.Nullable Sim sim, @NotNull String pin) {
        Uri uri = Uri.fromParts("tel", "*311*" + pin + "#",null);
        placeCall(sim,uri);
    }

    @Override
    public void borrowAirtime(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*303#",null);
        placeCall(sim,uri);
    }

    @Override
    public void borrowData(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*303#",null);
        placeCall(sim,uri);
    }

    @Override
    public void sendPleaseCallMe(Sim sim, Bundle bundle) {

    }

    @Override
    public void transferAirtime(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*321#",null);
        placeCall(sim,uri);
    }

    @Override
    public void transferData(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*321#",null);
        placeCall(sim,uri);
    }

    @Override
    public void cancelAutoRenew(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*305#",null);
        placeCall(sim,uri);
    }

    @Override
    public void callCustomerCare(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "300",null);
        placeCall(sim,uri);
    }

    @Override
    public void selfService(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*121#",null);
        placeCall(sim,uri);
    }

    @Override
    public void loadAirtimeFromBank(Sim sim, Bundle bundle) {
        if (bundle != null) {
            placeCall(sim,Uri.fromParts("tel",bundle.getString(BankAirtimeReveal.Companion.getRECHARGE_KEY()),null));
            Toast.makeText(context, bundle.getString(BankAirtimeReveal.Companion.getRECHARGE_KEY()), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void privateNumber(@Nullable Sim sim, @Nullable Bundle bundle) {
        if (bundle != null) {
            String phone = bundle.getString(PrivateNumberReveal.Companion.getPhonekey());
            placeCall(sim,Uri.fromParts("tel","#31#" + phone,null));
        }
    }

    @Override
    public void nationalNumber(Sim sim, Bundle bundle) {
        Uri uri = Uri.fromParts("tel", "*996#",null);
        placeCall(sim,uri);
    }


    @Override
    public void placeCall(Sim sim, @NonNull Uri uri) {
        Network.DefaultImpls.placeCall(this, sim, uri);
    }

    @NonNull
    @Override
    public String getNetworkName() {
        return INFO.NETWORK_NAME_AIRTEL;
    }

    @Override
    public int getNetworkLogoHolder() {
        return R.drawable.bg_sim_airtel;
    }

    @Override
    public int getNetworkLogo() {
        return R.drawable.logo_airtel;
    }
}
