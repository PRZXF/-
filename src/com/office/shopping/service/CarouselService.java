package com.office.shopping.service;

import com.office.shopping.dao.CarouselDAO;
import com.office.shopping.model.Carousel;

import java.util.List;

public class CarouselService {

    private CarouselDAO carouselDAO = new CarouselDAO();

    public int addCarousel(Carousel carousel) {
        return carouselDAO.addCarousel(carousel);
    }

    public boolean updateCarousel(Carousel carousel) {
        return carouselDAO.updateCarousel(carousel);
    }

    public boolean deleteCarousel(int id) {
        return carouselDAO.deleteCarousel(id);
    }

    public Carousel getCarouselById(int id) {
        return carouselDAO.getCarouselById(id);
    }

    public List<Carousel> getAllCarousels() {
        return carouselDAO.getAllCarousels();
    }

    public List<Carousel> getActiveCarousels() {
        return carouselDAO.getActiveCarousels();
    }

    public boolean toggleStatus(int id) {
        return carouselDAO.toggleStatus(id);
    }
}