#ifndef ARQCP_H
#define ARQCP_H

int encrypt_data(char *in, int key, char *out);
int decrypt_data(char *in, int key, char *out);
int extract_data(char* str, char* token, char* unit, int* value);
int format_command(char* op, int n, char *cmd);

#endif

