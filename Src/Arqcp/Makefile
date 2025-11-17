CC = riscv64-unknown-elf-gcc
CFLAGS = -march=rv32i -mabi=ilp32 -O0 -Wall
TARGET = arqcp_demo
SRC = main.c encrypt_data.s decrypt_data.s extract_data.s format_command.s enqueue_value.s dequeue_value.s


all: $(TARGET)

$(TARGET): $(SRC)
	$(CC) $(CFLAGS) $(SRC) -o $(TARGET)

run: $(TARGET)
    qemu-riscv32 ./$(TARGET)

clean:
	rm -f
