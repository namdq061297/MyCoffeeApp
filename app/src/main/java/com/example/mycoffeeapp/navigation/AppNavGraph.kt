package com.example.mycoffeeapp.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mycoffeeapp.data.local.LocalStorageService
import com.example.mycoffeeapp.local_storage.AccountStorage
import com.example.mycoffeeapp.local_storage.CartStorage
import com.example.mycoffeeapp.local_storage.WishlistStorage
import com.example.mycoffeeapp.mock.MockData
import com.example.mycoffeeapp.model.Product
import com.example.mycoffeeapp.model.RegistrationErrors
import com.example.mycoffeeapp.model.Wishlist
import com.example.mycoffeeapp.screens.home.HomeScreen
import com.example.mycoffeeapp.screens.order.OrderScreen
import com.example.mycoffeeapp.screens.product.ProductDetailScreen
import com.example.mycoffeeapp.screens.profile.ProfileScreen
import com.example.mycoffeeapp.screens.profile.RegisterScreen
import com.example.mycoffeeapp.screens.wishlist.WishlistScreen
import kotlinx.coroutines.launch

// Tên các route trong app
object Routes {
  const val HOME = "home"
  const val CART = "cart"
  const val WISHLIST = "wishlist"
  const val PROFILE = "profile"
  const val REGISTER = "register"
  const val PRODUCT_DETAIL = "product_detail/{productId}"

  fun productDetail(productId: Int) = "product_detail/$productId"
}

@Composable
fun AppNavGraph(
  localStorage: LocalStorageService,
  navController: NavHostController = rememberNavController(),
) {
  val cartStorage = remember(localStorage) { CartStorage(localStorage) }
  val wishlistStorage = remember(localStorage) { WishlistStorage(localStorage) }
  val accountStorage = remember(localStorage) { AccountStorage(localStorage) }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  val onWishlistClick: (Product) -> Unit = { product ->
    scope.launch { wishlistStorage.toggle(product.id) }
  }

  // Chuyển tab ở bottom bar. Chỉ cho phép các tab đã khai báo trong NavHost,
  // vì navigate tới route chưa khai báo sẽ làm app crash.
  val tabRoutes = setOf(Routes.HOME, Routes.CART, Routes.WISHLIST, Routes.PROFILE)
  val onBottomNavClick: (String) -> Unit = { route ->
    if (route in tabRoutes) {
      navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  NavHost(navController = navController, startDestination = Routes.HOME) {

    composable(Routes.HOME) {
      val wishlist by wishlistStorage.wishlist.collectAsState(initial = Wishlist(emptyList()))
      HomeScreen(
        onProductClick = { product ->
          navController.navigate(Routes.productDetail(product.id))
        },
        onBottomNavClick = onBottomNavClick,
        wishlist = wishlist,
        onWishlistClick = onWishlistClick,
      )
    }

    composable(Routes.PROFILE) {
      val session by accountStorage.session.collectAsState(initial = null)
      var loginError by remember { mutableStateOf<String?>(null) }
      // Chờ đọc xong phiên đăng nhập để không hiện nhầm form Login trong giây lát
      session?.let {
        ProfileScreen(
          account = it.account,
          loginError = loginError,
          onLogin = { email, password ->
            scope.launch {
              loginError = if (accountStorage.login(email, password)) {
                null
              } else {
                "Email or password is incorrect"
              }
            }
          },
          onSignUpClick = { navController.navigate(Routes.REGISTER) },
          onLogout = {
            loginError = null
            scope.launch { accountStorage.logout() }
          },
          onBottomNavClick = onBottomNavClick,
        )
      }
    }

    composable(Routes.REGISTER) {
      var errors by remember { mutableStateOf(RegistrationErrors()) }
      RegisterScreen(
        errors = errors,
        onSubmit = { form ->
          scope.launch {
            errors = accountStorage.register(form)
            // Đăng ký thành công thì đã tự đăng nhập: quay về tab Profile
            if (errors.isValid) navController.popBackStack()
          }
        },
        onBackClick = { navController.popBackStack() },
      )
    }

    composable(Routes.WISHLIST) {
      val wishlist by wishlistStorage.wishlist.collectAsState(initial = null)
      // Chờ đọc xong dữ liệu để không hiện nhầm "wishlist trống" trong giây lát
      wishlist?.let {
        WishlistScreen(
          products = it.products(MockData.productMockData),
          onProductClick = { product ->
            navController.navigate(Routes.productDetail(product.id))
          },
          onRemove = { product ->
            scope.launch { wishlistStorage.remove(product.id) }
          },
          onBottomNavClick = onBottomNavClick,
        )
      }
    }

    composable(Routes.CART) {
      val cartItems by cartStorage.cartItems.collectAsState(initial = null)
      // Chờ đọc xong dữ liệu để không hiện nhầm "giỏ trống" trong giây lát
      cartItems?.let { items ->
        OrderScreen(
          // Lấy lại Product mới nhất theo id: id ảnh trong R.drawable đã lưu
          // có thể không còn đúng sau khi build lại app
          items = items.mapNotNull { item ->
            MockData.productMockData.find { it.id == item.product.id }
              ?.let { product -> item.copy(product = product) }
          },
          onBackClick = { navController.popBackStack() },
          onChangeCount = { item, delta ->
            scope.launch { cartStorage.changeCount(item, delta) }
          },
          onBottomNavClick = onBottomNavClick,
        )
      }
    }

    composable(
      route = Routes.PRODUCT_DETAIL,
      arguments = listOf(navArgument("productId") { type = NavType.IntType }),
    ) { backStackEntry ->
      // Chỉ truyền id qua route, rồi tìm lại sản phẩm từ nguồn dữ liệu
      val productId = backStackEntry.arguments?.getInt("productId")
      val product = MockData.productMockData.find { it.id == productId }

      if (product == null) {
        // Không tìm thấy sản phẩm → quay về màn trước (side effect nên đặt trong LaunchedEffect)
        LaunchedEffect(Unit) { navController.popBackStack() }
      } else {
        val wishlist by wishlistStorage.wishlist.collectAsState(initial = Wishlist(emptyList()))
        ProductDetailScreen(
          product = product,
          onBackClick = { navController.popBackStack() },
          isInWishlist = wishlist.contains(product.id),
          onWishlistClick = { onWishlistClick(product) },
          onAddToCart = { selectedProduct, selectedSize ->
            scope.launch {
              cartStorage.addToCart(selectedProduct, selectedSize)
              // Chỉ chạy tới đây khi đã lưu xong
              Toast.makeText(
                context,
                "Added ${selectedProduct.name} (${selectedSize.label}) to cart",
                Toast.LENGTH_SHORT,
              ).show()
            }
          },
        )
      }
    }
  }
}
