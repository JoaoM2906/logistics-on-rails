package Src.warehouse.planning;

public enum SplitPolicy {
    SPLIT, // Fragmentar allocation se não couber inteira
    DEFER  // Adiar a allocation inteira para o próximo trolley
}
