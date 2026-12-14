package com.creus_torres.siliconluxury;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.creus_torres.siliconluxury.database.LocalDao;
import com.creus_torres.siliconluxury.ui.fragments.CarritoFragment;
import com.creus_torres.siliconluxury.ui.fragments.CatalogoFragment;
import com.creus_torres.siliconluxury.ui.fragments.FavoritosFragment;
import com.creus_torres.siliconluxury.ui.fragments.PedidosFragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_CATALOGO = "TAG_CATALOGO";
    private static final String TAG_CARRITO = "TAG_CARRITO";
    private static final String TAG_PEDIDOS = "TAG_PEDIDOS";
    private static final String TAG_FAVORITOS = "TAG_FAVORITOS";

    private BottomNavigationView bottomNavigationView;
    private View fragmentContainer;
    private LocalDao localDao;

    private Fragment fragmentCatalogo;
    private Fragment fragmentCarrito;
    private Fragment fragmentPedidos;
    private Fragment fragmentFavoritos;

    private String activeTag = TAG_CATALOGO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        localDao = new LocalDao(this);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fragmentContainer = findViewById(R.id.fragment_container);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initFragments(savedInstanceState);
        setupNavigation();
        actualizarBadgeCarrito();
    }

    private void initFragments(Bundle savedInstanceState) {
        FragmentManager fm = getSupportFragmentManager();

        if (savedInstanceState != null) {
            fragmentCatalogo = fm.findFragmentByTag(TAG_CATALOGO);
            fragmentCarrito = fm.findFragmentByTag(TAG_CARRITO);
            fragmentPedidos = fm.findFragmentByTag(TAG_PEDIDOS);
            fragmentFavoritos = fm.findFragmentByTag(TAG_FAVORITOS);
            activeTag = savedInstanceState.getString("ACTIVE_TAG", TAG_CATALOGO);
        }

        if (fragmentCatalogo == null) {
            fragmentCatalogo = new CatalogoFragment();
        }
        if (fragmentCarrito == null) {
            fragmentCarrito = new CarritoFragment();
        }
        if (fragmentPedidos == null) {
            fragmentPedidos = new PedidosFragment();
        }
        if (fragmentFavoritos == null) {
            fragmentFavoritos = new FavoritosFragment();
        }

        FragmentTransaction ft = fm.beginTransaction();

        if (!fragmentCatalogo.isAdded()) {
            ft.add(R.id.fragment_container, fragmentCatalogo, TAG_CATALOGO);
        }
        if (!fragmentCarrito.isAdded()) {
            ft.add(R.id.fragment_container, fragmentCarrito, TAG_CARRITO).hide(fragmentCarrito);
        }
        if (!fragmentPedidos.isAdded()) {
            ft.add(R.id.fragment_container, fragmentPedidos, TAG_PEDIDOS).hide(fragmentPedidos);
        }
        if (!fragmentFavoritos.isAdded()) {
            ft.add(R.id.fragment_container, fragmentFavoritos, TAG_FAVORITOS).hide(fragmentFavoritos);
        }

        showFragmentByTag(ft, activeTag);
        ft.commit();
    }

    private void setupNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            String targetTag = TAG_CATALOGO;

            if (itemId == R.id.nav_catalogo) {
                targetTag = TAG_CATALOGO;
            } else if (itemId == R.id.nav_carrito) {
                targetTag = TAG_CARRITO;
            } else if (itemId == R.id.nav_pedidos) {
                targetTag = TAG_PEDIDOS;
            } else if (itemId == R.id.nav_favoritos) {
                targetTag = TAG_FAVORITOS;
            }

            if (!targetTag.equals(activeTag)) {
                switchFragment(targetTag);
            }
            return true;
        });
    }

    private void switchFragment(String targetTag) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        showFragmentByTag(ft, targetTag);
        ft.commit();
        activeTag = targetTag;
        notificarFragmentoActivo(targetTag);
    }

    private void showFragmentByTag(FragmentTransaction ft, String targetTag) {
        FragmentManager fm = getSupportFragmentManager();
        Fragment fCatalogo = fm.findFragmentByTag(TAG_CATALOGO);
        Fragment fCarrito = fm.findFragmentByTag(TAG_CARRITO);
        Fragment fPedidos = fm.findFragmentByTag(TAG_PEDIDOS);
        Fragment fFavoritos = fm.findFragmentByTag(TAG_FAVORITOS);

        if (fCatalogo != null) ft.hide(fCatalogo);
        if (fCarrito != null) ft.hide(fCarrito);
        if (fPedidos != null) ft.hide(fPedidos);
        if (fFavoritos != null) ft.hide(fFavoritos);

        if (TAG_CATALOGO.equals(targetTag) && fCatalogo != null) {
            ft.show(fCatalogo);
        } else if (TAG_CARRITO.equals(targetTag) && fCarrito != null) {
            ft.show(fCarrito);
        } else if (TAG_PEDIDOS.equals(targetTag) && fPedidos != null) {
            ft.show(fPedidos);
        } else if (TAG_FAVORITOS.equals(targetTag) && fFavoritos != null) {
            ft.show(fFavoritos);
        }
    }

    private void notificarFragmentoActivo(String targetTag) {
        FragmentManager fm = getSupportFragmentManager();
        if (TAG_CATALOGO.equals(targetTag)) {
            Fragment f = fm.findFragmentByTag(TAG_CATALOGO);
            if (f instanceof CatalogoFragment && f.isAdded()) {
                ((CatalogoFragment) f).refrescarFavoritos();
            }
        } else if (TAG_CARRITO.equals(targetTag)) {
            Fragment f = fm.findFragmentByTag(TAG_CARRITO);
            if (f instanceof CarritoFragment && f.isAdded()) {
                ((CarritoFragment) f).recargarCarrito();
            }
        } else if (TAG_PEDIDOS.equals(targetTag)) {
            Fragment f = fm.findFragmentByTag(TAG_PEDIDOS);
            if (f instanceof PedidosFragment && f.isAdded()) {
                ((PedidosFragment) f).recargarPedidos();
            }
        } else if (TAG_FAVORITOS.equals(targetTag)) {
            Fragment f = fm.findFragmentByTag(TAG_FAVORITOS);
            if (f instanceof FavoritosFragment && f.isAdded()) {
                ((FavoritosFragment) f).recargarFavoritos();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("ACTIVE_TAG", activeTag);
    }

    public void navegarACatalogo() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_catalogo);
        }
    }

    public void mostrarSnackbar(String mensaje) {
        if (TextUtils.isEmpty(mensaje) || fragmentContainer == null) return;
        Snackbar snackbar = Snackbar.make(fragmentContainer, mensaje, Snackbar.LENGTH_SHORT);
        if (bottomNavigationView != null) {
            snackbar.setAnchorView(bottomNavigationView);
        }
        snackbar.setBackgroundTint(ContextCompat.getColor(this, R.color.surface_highest));
        snackbar.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        snackbar.show();
    }

    public void actualizarBadgeCarrito() {
        if (bottomNavigationView == null || localDao == null) return;

        int totalArticulos = localDao.obtenerTotalArticulosCarrito();
        if (totalArticulos > 0) {
            BadgeDrawable badge = bottomNavigationView.getOrCreateBadge(R.id.nav_carrito);
            badge.setVisible(true);
            badge.setNumber(totalArticulos);
            badge.setBackgroundColor(ContextCompat.getColor(this, R.color.accent_cyan));
            badge.setBadgeTextColor(ContextCompat.getColor(this, R.color.text_on_accent));
        } else {
            bottomNavigationView.removeBadge(R.id.nav_carrito);
        }
    }
}
