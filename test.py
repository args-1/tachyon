import sys


def decode(order_bin: str):
    order = [0, 0, 0, 0]

    order[0] = int(order_bin[0])
    order[1] = int(order_bin[1])
    order[2] = int("0b" + order_bin[2 : 2 + 31], 2)
    order[3] = int("0b" + order_bin[-31:], 2)

    print(order)


for elem in sys.argv[1:]:
    decode(elem)
