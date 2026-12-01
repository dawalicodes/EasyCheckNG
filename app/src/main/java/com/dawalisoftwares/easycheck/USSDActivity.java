package com.dawalisoftwares.easycheck;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.TransformExperimental;
import androidx.core.content.ContextCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

import com.dawalisoftwares.easycheck.adapters.QuickActionAdapter;
import com.dawalisoftwares.easycheck.adapters.USSDAdapter;
import com.dawalisoftwares.easycheck.adapters.USSDItemDecorator;
import com.dawalisoftwares.easycheck.database.DatabaseViewModel;
import com.dawalisoftwares.easycheck.database.ItemEntity;
import com.dawalisoftwares.easycheck.fragments.BankAirtimeReveal;
import com.dawalisoftwares.easycheck.fragments.BankServiceBottomSheet;
import com.dawalisoftwares.easycheck.fragments.NetworkLookUpReveal;
import com.dawalisoftwares.easycheck.fragments.PrivateNumberReveal;
import com.dawalisoftwares.easycheck.fragments.SelectSimReveal;
import com.dawalisoftwares.easycheck.interfaces.Bank;
import com.dawalisoftwares.easycheck.interfaces.EasyReveal;
import com.dawalisoftwares.easycheck.interfaces.OnPickContact;
import com.dawalisoftwares.easycheck.interfaces.OnSimSelected;
import com.dawalisoftwares.easycheck.view.USSDViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;

import java.util.ArrayList;
import java.util.List;

@TransformExperimental
public class USSDActivity extends AppCompatActivity implements OnSimSelected, OnPickContact {

    RecyclerView ussdRecycler;
    USSDAdapter adapter;
    QuickActionAdapter toolsAdapter;
    Context context;
    private SimCardManager simCardManager;
    private ArrayList<Object> items;
    private LinearLayoutManager ussdLayoutManager;
    private int opened = -1;
    private USSDViewModel viewModel;
    private List<Bank> banks;
    private View lastOpenedView;
    private final boolean dataLoaded = false;

    ActivityResultLauncher<Void> pickContact = registerForActivityResult(new ActivityResultContracts.PickContact(), result -> {
        {

            if (result != null) {
                ContentResolver contentResolver = getContentResolver();
                Cursor cursor = contentResolver.query(result, null, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);
                    String contactsId = cursor.getString(columnIndex);
                    cursor.close();

                    Cursor phoneCursor = contentResolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            new String[]{contactsId},
                            null);
                    if (phoneCursor != null && phoneCursor.moveToFirst()) {
                        int phoneColumnIndex = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                        String phoneNumber = phoneCursor.getString(phoneColumnIndex);
                        phoneCursor.close();
                        viewModel.setPhoneNumber(phoneNumber);
                    } else {
                        Toast.makeText(context, "No Phone Number Found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Unknown error", Toast.LENGTH_SHORT).show();
                }
            }
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashscreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ussdactivity);
        context = USSDActivity.this;
        Telecom.INSTANCE.setTelecomManager((TelecomManager) getApplicationContext().getSystemService(Context.TELECOM_SERVICE));
        viewModel = new ViewModelProvider(this).get(USSDViewModel.class);
        ussdRecycler = findViewById(R.id.ussd_recycler_view);
        GridView toolGridview = findViewById(R.id.tool_grid_view);
        TextView editActions = findViewById(R.id.edit_actions);
        if (editActions != null) {
            editActions.setOnClickListener(v -> {
                Intent intent = new Intent(context, EditQuickActionsActivity.class);
                startActivity(intent);
            });
        }

        View settingsButton = findViewById(R.id.settings_button);
        if (settingsButton != null) {
            settingsButton.setOnClickListener(v -> {
                Intent intent = new Intent(context, SettingsActivity.class);
                startActivity(intent);
            });
        }

        View networkCard = findViewById(R.id.network_card);
        if (networkCard != null) {
            networkCard.setOnClickListener(v -> openSimSettings());
        }

        DatabaseViewModel databaseViewModel = new ViewModelProvider(this).get(DatabaseViewModel.class);
        simCardManager = SimCardManager.getInstance(context);

        Sim defaultSim = simCardManager.getDefaultSim();
        if (defaultSim != null) {
            ImageView simIcon = findViewById(R.id.network_icon);
            MaterialCardView simIconHolder = findViewById(R.id.network_icon_holder);
            TextView simName = findViewById(R.id.network_name);

            simIcon.setImageResource(defaultSim.getNetwork().getNetworkLogo());
            simIconHolder.setBackground(getDrawable(defaultSim.getNetwork().getNetworkLogoHolder()));
            simName.setText(defaultSim.getNetwork().getNetworkName());
        }

        banks = Bank.Companion.getAllBanks();

        splashscreen.setKeepOnScreenCondition(() -> dataLoaded);
        items = new ArrayList<>();
        List<ItemEntity> quickActions = new ArrayList<>(4);

        toolsAdapter = new QuickActionAdapter(context,quickActions, (view, name, description, position) -> {

            if (simCardManager.canMakeCall()) {

                List<Sim> sims = simCardManager.getActiveSimCards();
                if (defaultSim != null) {
                    switch (name) {
                        case INFO.LOAD_AIRTIME:
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                startActivity(new Intent(context, ScanCardActivity.class));
                            } else {
                                if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                                    showPermissionRationale(new String[]{Manifest.permission.CAMERA}, INFO.CAMERA_REQUEST_CODE, getString(R.string.request_rationale_camera));
                                } else {
                                    requestPermissions(new String[]{Manifest.permission.CAMERA}, INFO.CAMERA_REQUEST_CODE);
                                }
                            }
                            break;
                        case INFO.LOAD_AIRTIME_FROM_BANK:
                            addAndReAdjust(view, -1, new BankAirtimeReveal(sims,banks));
                            break;
                        case INFO.NETWORK_LOOKUP:
                            addAndReAdjust(view, -1, new NetworkLookUpReveal());
                            break;
                        case INFO.PRIVATE_NUMBER:
                            addAndReAdjust(view, -1, new PrivateNumberReveal(sims, name));
                            break;
                        default:
                            onSimSelected(defaultSim, null, name);

                            break;
                    }

                } else {
                    if (INFO.isActivityValid(this)) {
                        new MaterialAlertDialogBuilder(this).setMessage("No sim cards detected, insert sim and try again").setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.cancel();
                            }
                        }).create().show();
                    }
                }
            } else {
                if (shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE) || shouldShowRequestPermissionRationale(Manifest.permission.CALL_PHONE)) {
                    showPermissionRationale(new String[]{Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE}, INFO.READ_PHONE_STATE_CALL_PHONE_REQUEST, getString(R.string.request_rationale_one));
                } else {
                    requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE, Manifest.permission.CALL_PHONE}, INFO.READ_PHONE_STATE_CALL_PHONE_REQUEST);
                }
            }
        });

        toolGridview.setAdapter(toolsAdapter);
        ussdLayoutManager = new LinearLayoutManager(context) {
            @Override
            public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state, int position) {
                super.smoothScrollToPosition(recyclerView, state, position);
                RecyclerView.SmoothScroller smoothScroller = new LinearSmoothScroller(context);
                smoothScroller.setTargetPosition(position);
                setSmoothScrollbarEnabled(true);
                startSmoothScroll(smoothScroller);
            }
        };
        ussdLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        ussdRecycler.setLayoutManager(ussdLayoutManager);
        ussdRecycler.setHasFixedSize(false);

        // 2. Observe database changes
        View shimmerLayout = findViewById(R.id.shimmer_layout);
        View contentLayout = findViewById(R.id.content_layout);

        databaseViewModel.getItems().observe(this, itemEntities -> {
            items.clear();
            items.addAll(itemEntities);
            adapter.notifyDataSetChanged();
            if (itemEntities != null && !itemEntities.isEmpty()) {
                if (shimmerLayout != null) shimmerLayout.setVisibility(View.GONE);
                if (contentLayout != null) contentLayout.setVisibility(View.VISIBLE);
            }
        });

        databaseViewModel.getQuickActions().observe(this, quickActionEntities -> {
            quickActions.clear();
            quickActions.addAll(quickActionEntities);
            toolsAdapter.notifyDataSetChanged();
            if (quickActionEntities != null && !quickActionEntities.isEmpty()) {
                if (shimmerLayout != null) shimmerLayout.setVisibility(View.GONE);
                if (contentLayout != null) contentLayout.setVisibility(View.VISIBLE);
            }
        });
        adapter = new USSDAdapter(items);
        ussdRecycler.addItemDecoration(new USSDItemDecorator());
        adapter.setOnItemClickListener((view, action, description, position) -> {

            if (simCardManager.canMakeCall()) {

                int numberOfActiveSim = simCardManager.getNumberOfActiveSims();
                List<Sim> sims = simCardManager.getActiveSimCards();
                if (numberOfActiveSim > 0) {
                    switch (action) {
                        case INFO.LOAD_AIRTIME:
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                startActivity(new Intent(context, ScanCardActivity.class));
                            } else {
                                if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                                    showPermissionRationale(new String[]{Manifest.permission.CAMERA}, INFO.CAMERA_REQUEST_CODE, getString(R.string.request_rationale_camera));
                                } else {
                                    requestPermissions(new String[]{Manifest.permission.CAMERA}, INFO.CAMERA_REQUEST_CODE);
                                }
                            }
                            break;
                        case INFO.LOAD_AIRTIME_FROM_BANK:
                            addAndReAdjust(view, position, new BankAirtimeReveal(sims,banks));
                            break;
                        case INFO.NETWORK_LOOKUP:
                            addAndReAdjust(view, position, new NetworkLookUpReveal());
                            break;
                        case INFO.PRIVATE_NUMBER:
                            addAndReAdjust(view, position, new PrivateNumberReveal(sims, action));
                            break;
                        default:
                            if (numberOfActiveSim == 1) {
                                onSimSelected(sims.get(0), null, action);
                            } else {
                                addAndReAdjust(view, position, new SelectSimReveal(sims, action, null));
                            }
                            break;
                    }

                } else {
                    if (INFO.isActivityValid(this)) {
                        new MaterialAlertDialogBuilder(this).setMessage("No sim cards detected, insert sim and try again").setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.cancel();
                            }
                        }).create().show();
                    }
                }
            } else {
                if (shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE) || shouldShowRequestPermissionRationale(Manifest.permission.CALL_PHONE)) {
                    showPermissionRationale(new String[]{Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE}, INFO.READ_PHONE_STATE_CALL_PHONE_REQUEST, getString(R.string.request_rationale_one));
                } else {
                    requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE, Manifest.permission.CALL_PHONE}, INFO.READ_PHONE_STATE_CALL_PHONE_REQUEST);
                }
            }
        });
        ussdRecycler.setAdapter(adapter);


    }

    private void showPermissionRationale(String[] permissions, int code, String message) {
        if (!INFO.isActivityValid(context)) return;
        new MaterialAlertDialogBuilder(context).setMessage(message)
                .setPositiveButton(android.R.string.ok, (dialogInterface, i) -> requestPermissions(permissions, code)).setNegativeButton(android.R.string.cancel, (dialogInterface, i) -> dialogInterface.cancel()).create().show();
    }

    private void addAndReAdjust(View view, int position, EasyReveal easyReveal) {
        if (revealIsOpened() && clickedIsNotRevealParent(position)) {
            int temp = opened;
            removeReveal(view, getRevealPosition());
            if (temp < position) {
                addReveal(view, easyReveal, position);
            } else {
                addReveal(view, easyReveal, position + 1);
            }
        } else if (revealIsOpened() && clickedIsRevealParent(position)) {
            removeReveal(view, getRevealPosition());
        } else {
            addReveal(view, easyReveal, position + 1);
        }
    }

    private boolean revealIsOpened() {
        return opened != -1;
    }

    private boolean clickedIsRevealParent(int position) {
        return position == (opened - 1);
    }

    private boolean clickedIsNotRevealParent(int position) {
        return position != (opened - 1);
    }

    private int getRevealPosition() {
        return opened;
    }

    private void setRevealPosition(int position) {
        opened = position;
        if (adapter != null) {
            adapter.setOpenedPosition(position);
        }
    }

    private void addReveal(View view, EasyReveal reveal, int position) {
        items.add(position, reveal);
        adapter.notifyItemInserted(position);
        lastOpenedView = view;
        if (view != null) {
            if (view instanceof MaterialCardView) {
                MaterialCardView cardView = (MaterialCardView) view;
                ShapeAppearanceModel cardAppearance = new ShapeAppearanceModel.Builder(cardView.getShapeAppearanceModel()).setBottomRightCorner(CornerFamily.CUT, 0).setBottomLeftCorner(CornerFamily.CUT, 0).build();
                cardView.setShapeAppearanceModel(cardAppearance);
            }
            View arrowView = view.findViewById(R.id.service_arrow);
            if (arrowView != null) {
                arrowView.animate().rotation(90f).setDuration(800).start();
            }
        }

        if (ussdLayoutManager.findLastCompletelyVisibleItemPosition() < position) {
            ussdRecycler.scrollToPosition(position);
        }
        setRevealPosition(position);
    }

    private void removeReveal(View view, int position) {
        items.remove(position);
        adapter.notifyItemRemoved(position);
        View viewToReset = (lastOpenedView != null) ? lastOpenedView : view;
        if (viewToReset != null) {
            if (viewToReset instanceof MaterialCardView cardView) {
                ShapeAppearanceModel cardAppearance = new ShapeAppearanceModel.Builder(cardView.getShapeAppearanceModel()).setBottomRightCorner(CornerFamily.ROUNDED, 8).setBottomLeftCorner(CornerFamily.ROUNDED, 8).build();
                cardView.setShapeAppearanceModel(cardAppearance);
            }
            View arrowView = viewToReset.findViewById(R.id.service_arrow);
            if (arrowView != null) {
                arrowView.animate().rotation(0f).setDuration(800).start();
            }
        }
        lastOpenedView = null;
        setRevealPosition(-1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ThemeManager.INSTANCE.getHasThemeChanged()) {
            ThemeManager.INSTANCE.setHasThemeChanged(false);
            recreate();
        }
    }

    @Override
    public void onPick() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)) {
                showPermissionRationale(new String[]{Manifest.permission.READ_CONTACTS}, INFO.READ_CONTACT_REQUEST, getResources().getString(R.string.contact_permission));
            } else {
                requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, INFO.READ_CONTACT_REQUEST);
            }
        } else {
            pickContact.launch(null);
        }
    }


    @Override
    public void onSimSelected(@NonNull Sim sim, @Nullable Bundle bundle, @NonNull String action) {
        if (sim.getNetwork() != null) {

            switch (action) {
                case INFO.CHECK_AIRTIME_BALANCE:
                    sim.getNetwork().checkAirtimeBalance(sim, bundle);
                    break;
                case INFO.CHECK_DATA_BALANCE:
                    sim.getNetwork().checkDataBalance(sim, bundle);
                    break;
                case INFO.CHECK_PHONE_NUMBER:
                    sim.getNetwork().checkPhoneNumber(sim, bundle);
                    break;
                case INFO.CHECK_TARIFF_PLAN:
                    sim.getNetwork().checkTariffPlan(sim, bundle);
                    break;
                case INFO.BUY_DATA:
                    sim.getNetwork().buyData(sim, bundle);
                    break;
                case INFO.BORROW_AIRTIME:
                    sim.getNetwork().borrowAirtime(sim, bundle);
                    break;
                case INFO.BORROW_DATA:
                    sim.getNetwork().borrowData(sim, bundle);
                    break;
                case INFO.BANK_SERVICE:
                    if (!isFinishing() && !isDestroyed() && !getSupportFragmentManager().isStateSaved()) {
                        BankServiceBottomSheet bankServiceBottomSheet = new BankServiceBottomSheet(sim,banks);
                        bankServiceBottomSheet.show(getSupportFragmentManager(), "bankService");
                    }
                    break;
                case INFO.CANCEL_AUTO_RENEW:
                    sim.getNetwork().cancelAutoRenew(sim, bundle);
                    break;
                case INFO.CALL_CUSTOMER_CARE:
                    sim.getNetwork().callCustomerCare(sim, bundle);
                    break;
                case INFO.SELF_SERVICE:
                    sim.getNetwork().selfService(sim, bundle);
                    break;
                case INFO.LOAD_AIRTIME_FROM_BANK:
                    sim.getNetwork().loadAirtimeFromBank(sim, bundle);
                    break;
                case INFO.CHECK_NIN:
                    sim.getNetwork().nationalNumber(sim, bundle);
                    break;
                case INFO.PRIVATE_NUMBER:
                    sim.getNetwork().privateNumber(sim, bundle);
                    break;
                case INFO.TRANSFER_AIRTIME:
                    sim.getNetwork().transferAirtime(sim, bundle);
                    break;
                case INFO.TRANSFER_DATA:
                    sim.getNetwork().transferData(sim, bundle);
                    break;
            }

        } else {
            if (INFO.isActivityValid(context)) {
                new MaterialAlertDialogBuilder(context).setMessage("This Sim card is not supported")
                        .setPositiveButton(android.R.string.ok, (dialogInterface, i) -> dialogInterface.cancel()).create().show();
            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == INFO.CAMERA_REQUEST_CODE && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startActivity(new Intent(context, ScanCardActivity.class));
        } else if (requestCode == INFO.READ_CONTACT_REQUEST && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            pickContact.launch(null);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.phone) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("tel:")));
            return true;
        }
        return false;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.action_bar_menu, menu);
        return true;
    }

    private void openSimSettings() {
        Intent intent = new Intent("android.settings.SIM_CARD_SETTINGS");
        try {
            startActivity(intent);
        } catch (Exception e1) {
            try {
                Intent intentNetwork = new Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS);
                startActivity(intentNetwork);
            } catch (Exception e2) {
                try {
                    Intent intentWireless = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
                    startActivity(intentWireless);
                } catch (Exception e3) {
                    try {
                        Intent intentSettings = new Intent(Settings.ACTION_SETTINGS);
                        startActivity(intentSettings);
                    } catch (Exception e4) {
                        Toast.makeText(context, "Unable to open SIM settings", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }
}