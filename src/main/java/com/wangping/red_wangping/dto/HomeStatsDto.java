package com.wangping.red_wangping.dto;

/**
 * Homepage aggregate stats.
 */
public class HomeStatsDto {
    private Long martyrTotal;
    private Long unknownTotal;
    private Long namedTotal;
    private Long steps;
    private Long flowers;
    private Long starsLit;

    public Long getMartyrTotal() { return martyrTotal; }
    public void setMartyrTotal(Long martyrTotal) { this.martyrTotal = martyrTotal; }
    public Long getUnknownTotal() { return unknownTotal; }
    public void setUnknownTotal(Long unknownTotal) { this.unknownTotal = unknownTotal; }
    public Long getNamedTotal() { return namedTotal; }
    public void setNamedTotal(Long namedTotal) { this.namedTotal = namedTotal; }
    public Long getSteps() { return steps; }
    public void setSteps(Long steps) { this.steps = steps; }
    public Long getFlowers() { return flowers; }
    public void setFlowers(Long flowers) { this.flowers = flowers; }
    public Long getStarsLit() { return starsLit; }
    public void setStarsLit(Long starsLit) { this.starsLit = starsLit; }
}