with open('runelite-client/src/main/resources/overlay_index', 'wb') as f:
    f.write(b'\x00\x00\x00\x00')  # count = 0