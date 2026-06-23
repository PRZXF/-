package com.office.shopping.service;

import com.office.shopping.dao.FavoriteDAO;
import com.office.shopping.dao.ProductDAO;
import com.office.shopping.dao.UserDAO;
import com.office.shopping.model.Favorite;
import com.office.shopping.model.Product;
import com.office.shopping.model.User;

import java.util.Date;
import java.util.List;

/**
 * 用户收藏服务类
 * <p>
 * 负责用户收藏相关的业务逻辑处理，包括添加收藏、取消收藏、查询收藏等功能
 * 支持商品收藏和店铺收藏两种类型
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class FavoriteService {

    private FavoriteDAO favoriteDAO = new FavoriteDAO();
    private ProductDAO productDAO = new ProductDAO();
    private UserDAO userDAO = new UserDAO();

    /**
     * 添加商品收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否添加成功
     */
    public boolean addProductFavorite(int userId, int productId) {
        // 检查商品是否存在
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            System.out.println("商品不存在");
            return false;
        }

        // 检查是否已收藏
        if (favoriteDAO.isProductFavorited(userId, productId)) {
            System.out.println("已经收藏过该商品");
            return false;
        }

        // 创建收藏记录
        Favorite favorite = new Favorite(userId, productId);
        favorite.setCreateTime(new Date());

        int result = favoriteDAO.addProductFavorite(favorite);
        if (result > 0) {
            System.out.println("收藏成功");
            return true;
        }

        System.out.println("收藏失败");
        return false;
    }

    /**
     * 添加店铺收藏
     *
     * @param userId   用户ID
     * @param sellerId 店铺ID
     * @return 是否添加成功
     */
    public boolean addShopFavorite(int userId, int sellerId) {
        // 检查店铺是否存在
        User seller = userDAO.getUserById(sellerId);
        if (seller == null) {
            System.out.println("店铺不存在");
            return false;
        }

        // 检查是否已收藏
        if (favoriteDAO.isShopFavorited(userId, sellerId)) {
            System.out.println("已经收藏过该店铺");
            return false;
        }

        // 创建收藏记录
        Favorite favorite = new Favorite(userId, sellerId, "shop");
        favorite.setCreateTime(new Date());

        int result = favoriteDAO.addShopFavorite(favorite);
        if (result > 0) {
            System.out.println("店铺收藏成功");
            return true;
        }

        System.out.println("店铺收藏失败");
        return false;
    }

    /**
     * 取消商品收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否取消成功
     */
    public boolean removeProductFavorite(int userId, int productId) {
        if (!favoriteDAO.isProductFavorited(userId, productId)) {
            System.out.println("未收藏该商品");
            return false;
        }

        if (favoriteDAO.removeProductFavorite(userId, productId)) {
            System.out.println("取消收藏成功");
            return true;
        }

        System.out.println("取消收藏失败");
        return false;
    }

    /**
     * 取消店铺收藏
     *
     * @param userId   用户ID
     * @param sellerId 店铺ID
     * @return 是否取消成功
     */
    public boolean removeShopFavorite(int userId, int sellerId) {
        if (!favoriteDAO.isShopFavorited(userId, sellerId)) {
            System.out.println("未收藏该店铺");
            return false;
        }

        if (favoriteDAO.removeShopFavorite(userId, sellerId)) {
            System.out.println("取消店铺收藏成功");
            return true;
        }

        System.out.println("取消店铺收藏失败");
        return false;
    }

    /**
     * 检查用户是否已收藏该商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否已收藏
     */
    public boolean isProductFavorited(int userId, int productId) {
        return favoriteDAO.isProductFavorited(userId, productId);
    }

    /**
     * 检查用户是否已收藏该店铺
     *
     * @param userId   用户ID
     * @param sellerId 店铺ID
     * @return 是否已收藏
     */
    public boolean isShopFavorited(int userId, int sellerId) {
        return favoriteDAO.isShopFavorited(userId, sellerId);
    }

    /**
     * 获取用户商品收藏列表
     *
     * @param userId 用户ID
     * @return 商品收藏列表
     */
    public List<Favorite> getUserProductFavorites(int userId) {
        return favoriteDAO.getUserProductFavorites(userId);
    }

    /**
     * 获取用户店铺收藏列表
     *
     * @param userId 用户ID
     * @return 店铺收藏列表
     */
    public List<Favorite> getUserShopFavorites(int userId) {
        return favoriteDAO.getUserShopFavorites(userId);
    }

    /**
     * 获取用户收藏的商品ID列表
     *
     * @param userId 用户ID
     * @return 商品ID列表
     */
    public List<Integer> getUserFavoriteProductIds(int userId) {
        return favoriteDAO.getUserFavoriteProductIds(userId);
    }

    /**
     * 获取用户收藏的店铺ID列表
     *
     * @param userId 用户ID
     * @return 店铺ID列表
     */
    public List<Integer> getUserFavoriteSellerIds(int userId) {
        return favoriteDAO.getUserFavoriteSellerIds(userId);
    }

    /**
     * 获取用户收藏的商品列表
     *
     * @param userId 用户ID
     * @return 商品列表
     */
    public List<Product> getUserFavoriteProducts(int userId) {
        List<Integer> productIds = favoriteDAO.getUserFavoriteProductIds(userId);
        List<Product> products = new java.util.ArrayList<>();

        for (Integer productId : productIds) {
            Product product = productDAO.getProductById(productId);
            if (product != null) {
                products.add(product);
            }
        }

        return products;
    }

    /**
     * 获取用户收藏的店铺列表
     *
     * @param userId 用户ID
     * @return 店铺列表
     */
    public List<User> getUserFavoriteShops(int userId) {
        List<Integer> sellerIds = favoriteDAO.getUserFavoriteSellerIds(userId);
        List<User> shops = new java.util.ArrayList<>();

        for (Integer sellerId : sellerIds) {
            User seller = userDAO.getUserById(sellerId);
            if (seller != null) {
                shops.add(seller);
            }
        }

        return shops;
    }

    /**
     * 获取用户商品收藏数量
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    public int getUserProductFavoriteCount(int userId) {
        return favoriteDAO.getUserProductFavoriteCount(userId);
    }

    /**
     * 获取用户店铺收藏数量
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    public int getUserShopFavoriteCount(int userId) {
        return favoriteDAO.getUserShopFavoriteCount(userId);
    }

    /**
     * 获取用户总收藏数量（兼容旧方法）
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    public int getUserFavoriteCount(int userId) {
        return favoriteDAO.getUserFavoriteCount(userId);
    }

    /**
     * 切换商品收藏状态
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 当前收藏状态（true为已收藏，false为未收藏）
     */
    public boolean toggleProductFavorite(int userId, int productId) {
        if (favoriteDAO.isProductFavorited(userId, productId)) {
            removeProductFavorite(userId, productId);
            return false;
        } else {
            addProductFavorite(userId, productId);
            return true;
        }
    }

    /**
     * 切换店铺收藏状态
     *
     * @param userId   用户ID
     * @param sellerId 店铺ID
     * @return 当前收藏状态（true为已收藏，false为未收藏）
     */
    public boolean toggleShopFavorite(int userId, int sellerId) {
        if (favoriteDAO.isShopFavorited(userId, sellerId)) {
            removeShopFavorite(userId, sellerId);
            return false;
        } else {
            addShopFavorite(userId, sellerId);
            return true;
        }
    }

    // ============ 以下为兼容旧方法 ============

    /**
     * 添加收藏（兼容旧方法，添加商品收藏）
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否添加成功
     */
    public boolean addFavorite(int userId, int productId) {
        return addProductFavorite(userId, productId);
    }

    /**
     * 取消收藏（兼容旧方法，取消商品收藏）
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否取消成功
     */
    public boolean removeFavorite(int userId, int productId) {
        return removeProductFavorite(userId, productId);
    }

    /**
     * 检查用户是否已收藏该商品（兼容旧方法）
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否已收藏
     */
    public boolean isFavorited(int userId, int productId) {
        return isProductFavorited(userId, productId);
    }

    /**
     * 获取用户收藏列表（兼容旧方法，获取商品收藏）
     *
     * @param userId 用户ID
     * @return 收藏列表
     */
    public List<Favorite> getUserFavorites(int userId) {
        return getUserProductFavorites(userId);
    }

    /**
     * 切换收藏状态（兼容旧方法，切换商品收藏）
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 当前收藏状态（true为已收藏，false为未收藏）
     */
    public boolean toggleFavorite(int userId, int productId) {
        return toggleProductFavorite(userId, productId);
    }
}