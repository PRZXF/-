package com.office.shopping.service;

import com.office.shopping.dao.FavoriteDAO;
import com.office.shopping.dao.ProductDAO;
import com.office.shopping.model.Favorite;
import com.office.shopping.model.Product;

import java.util.Date;
import java.util.List;

/**
 * 用户收藏服务类
 * <p>
 * 负责用户收藏相关的业务逻辑处理，包括添加收藏、取消收藏、查询收藏等功能
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class FavoriteService {

    private FavoriteDAO favoriteDAO = new FavoriteDAO();
    private ProductDAO productDAO = new ProductDAO();

    /**
     * 添加收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否添加成功
     */
    public boolean addFavorite(int userId, int productId) {
        // 检查商品是否存在
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            System.out.println("商品不存在");
            return false;
        }

        // 检查是否已收藏
        if (favoriteDAO.isFavorited(userId, productId)) {
            System.out.println("已经收藏过该商品");
            return false;
        }

        // 创建收藏记录
        Favorite favorite = new Favorite(userId, productId);
        favorite.setCreateTime(new Date());

        int result = favoriteDAO.addFavorite(favorite);
        if (result > 0) {
            System.out.println("收藏成功");
            return true;
        }

        System.out.println("收藏失败");
        return false;
    }

    /**
     * 取消收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否取消成功
     */
    public boolean removeFavorite(int userId, int productId) {
        if (!favoriteDAO.isFavorited(userId, productId)) {
            System.out.println("未收藏该商品");
            return false;
        }

        if (favoriteDAO.removeFavorite(userId, productId)) {
            System.out.println("取消收藏成功");
            return true;
        }

        System.out.println("取消收藏失败");
        return false;
    }

    /**
     * 检查用户是否已收藏该商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否已收藏
     */
    public boolean isFavorited(int userId, int productId) {
        return favoriteDAO.isFavorited(userId, productId);
    }

    /**
     * 获取用户收藏列表
     *
     * @param userId 用户ID
     * @return 收藏列表
     */
    public List<Favorite> getUserFavorites(int userId) {
        return favoriteDAO.getUserFavorites(userId);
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
     * 获取用户收藏数量
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    public int getUserFavoriteCount(int userId) {
        return favoriteDAO.getUserFavoriteCount(userId);
    }

    /**
     * 切换收藏状态
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 当前收藏状态（true为已收藏，false为未收藏）
     */
    public boolean toggleFavorite(int userId, int productId) {
        if (favoriteDAO.isFavorited(userId, productId)) {
            removeFavorite(userId, productId);
            return false;
        } else {
            addFavorite(userId, productId);
            return true;
        }
    }
}
