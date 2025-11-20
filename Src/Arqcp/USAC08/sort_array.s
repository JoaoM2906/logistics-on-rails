
# int sort_array(int* vec, int length, char order)
# Sorts an array of integers in place.
# order = 1 → ascending
# order = 0 → descending
# Returns 1 on success, 0 if length <= 0

.section .text
.globl sort_array

sort_array:
    blez    a1, fail               # if length <= 0 → return 0

    addi    t0, a1, -1             # t0 = i = length - 1 (outer loop counter)

outer_loop:
    blez    t0, success            # if no more passes needed → done
    li      t1, 0                  # t1 = j = 0 (inner loop index)

inner_loop:
    bge     t1, t0, next_pass      # if j >= i → end of this pass

    # Load vec[j] and vec[j+1]
    slli    t2, t1, 2              # t2 = j * 4
    add     t2, a0, t2             # t2 = &vec[j]
    addi    t3, t1, 1              # t3 = j + 1
    slli    t3, t3, 2
    add     t3, a0, t3             # t3 = &vec[j+1]

    lw      t4, 0(t2)              # t4 = vec[j]
    lw      t5, 0(t3)              # t5 = vec[j+1]

    # Choose sorting order
    bnez    a2, ascending          # if order == 1 → ascending

descending:
    bge     t4, t5, no_swap        # descending: swap if vec[j] < vec[j+1]
    j       swap

ascending:
    ble     t4, t5, no_swap        # ascending: swap if vec[j] > vec[j+1]

swap:
    sw      t5, 0(t2)              # vec[j]     = vec[j+1]
    sw      t4, 0(t3)              # vec[j+1]   = old vec[j]

no_swap:
    addi    t1, t1, 1              # j++
    j       inner_loop

next_pass:
    addi    t0, t0, -1             # i--
    j       outer_loop

success:
    li      a0, 1                  # return 1
    ret

fail:
    li      a0, 0                  # return 0
    ret