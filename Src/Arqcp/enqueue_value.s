    .text
    .globl enqueue_value

enqueue_value:
    addi    sp, sp, -16
    sw      ra, 12(sp)

    lw      t0, 0(a2)
    blt     t0, a1, NOT_FULL

FULL:
    lw      t1, 0(a4)
    slli    t2, t1, 2
    add     t3, a0, t2
    sw      a5, 0(t3)

    addi    t1, t1, 1
    bne     t1, a1, FH1
    li      t1, 0
FH1:
    sw      t1, 0(a4)

    lw      t4, 0(a3)
    addi    t4, t4, 1
    bne     t4, a1, FT1
    li      t4, 0
FT1:
    sw      t4, 0(a3)

    j       CHECK_FULL

NOT_FULL:
    lw      t1, 0(a4)
    slli    t2, t1, 2
    add     t3, a0, t2
    sw      a5, 0(t3)

    addi    t1, t1, 1
    bne     t1, a1, FH2
    li      t1, 0
FH2:
    sw      t1, 0(a4)

    addi    t0, t0, 1
    sw      t0, 0(a2)

CHECK_FULL:
    lw      t0, 0(a2)
    beq     t0, a1, RETURN_ONE

    li      a0, 0
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

RETURN_ONE:
    li      a0, 1
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret
