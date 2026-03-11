/*
 * Copyright 2026 Antonio <antonio@vieiro.net>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.eclipse.temurin.compliance;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.concurrent.Callable;
import javax.imageio.ImageIO;
import picocli.CommandLine;

/**
 * Computes the hash of an image.
 */
public final class Hasher implements Callable<Integer> {

    public static final class HashData {

        public final String algorithm;
        public final String hash;

        public HashData(String algorithm, String hash) {
            this.algorithm = algorithm;
            this.hash = hash;
        }
    }

    public static void main(String[] args) throws Exception {
        new CommandLine(new Hasher()).execute(args);
    }

    @CommandLine.Parameters(paramLabel = "image", description = "One or more files to compute the hash")
    private File[] files;

    @Override
    public Integer call() throws Exception {
        if (files == null || files.length == 0) {
            System.err.println("No input images specified.");
            return 1;
        }

        final String[] algorithms = {"MD5"};

        for (File file : files) {
            for (String algorithm : algorithms) {
                HashData data = processFile(file, algorithm);
                System.out.format("%s:%s:%s%n", file.getName(), data.algorithm, data.hash);
            }
        }

        return 0;
    }

    public static final HashData processFile(File file, String algorithm) throws Exception {
        BufferedImage image = ImageIO.read(file);
        return processFile(image, algorithm);
    }

    public static final HashData processFile(InputStream input, String algorithm) throws Exception {
        BufferedImage image = ImageIO.read(input);
        return processFile(image, algorithm);
    }

    private static final HashData processFile(BufferedImage image, String algorithm) throws Exception {
        // https://github.com/corretto/arctic/blob/main/common/src/main/java/com/amazon/corretto/arctic/common/backend/impl/MessageDigestHashCalculator.java#L35
        final int[] data = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        final ByteBuffer byteBuffer = ByteBuffer.allocate(data.length * 4);
        byteBuffer.asIntBuffer().put(data);
        final MessageDigest messageDigest = MessageDigest.getInstance(algorithm);
        messageDigest.update(byteBuffer);
        final BigInteger bigInt = new BigInteger(1, messageDigest.digest());
        String hash = bigInt.toString(16);
        return new HashData(algorithm, hash);
    }

}
