package com.finalprojectgroupae.immunization.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Utility class for loading and displaying images from the photos folder.
 * Handles all necessary exceptions and provides fallback options.
 */
public class ImageLoader {
    private static final String TAG = "ImageLoader";
    private static final String PHOTOS_FOLDER = "photos";

    /**
     * Loads an image from the photos folder and displays it in an ImageView.
     * Handles all exceptions gracefully with fallback options.
     *
     * @param context The context to use for loading resources
     * @param imageView The ImageView to display the image in
     * @param photoPath The path to the photo file (relative to photos folder or absolute path)
     * @param placeholderResId Optional placeholder drawable resource ID (0 if not needed)
     * @param errorResId Optional error drawable resource ID (0 if not needed)
     */
    public static void loadPhoto(Context context, ImageView imageView, @Nullable String photoPath, 
                                 int placeholderResId, int errorResId) {
        if (context == null || imageView == null) {
            Log.e(TAG, "Context or ImageView is null");
            return;
        }

        // If no photo path provided, show placeholder or hide image
        if (photoPath == null || photoPath.trim().isEmpty()) {
            if (errorResId != 0) {
                imageView.setImageResource(errorResId);
            } else {
                imageView.setImageDrawable(null);
            }
            return;
        }

        try {
            // Try to load from photos folder first
            File photoFile = getPhotoFile(context, photoPath);
            
            if (photoFile != null && photoFile.exists() && photoFile.isFile()) {
                // Use Glide for efficient image loading with caching
                loadWithGlide(context, imageView, Uri.fromFile(photoFile), placeholderResId, errorResId);
            } else {
                // Try as absolute path
                File absoluteFile = new File(photoPath);
                if (absoluteFile.exists() && absoluteFile.isFile()) {
                    loadWithGlide(context, imageView, Uri.fromFile(absoluteFile), placeholderResId, errorResId);
                } else {
                    // Try loading from assets
                    try {
                        InputStream inputStream = context.getAssets().open(PHOTOS_FOLDER + "/" + photoPath);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        if (bitmap != null) {
                            imageView.setImageBitmap(bitmap);
                        } else {
                            throw new IOException("Failed to decode bitmap from assets");
                        }
                        inputStream.close();
                    } catch (IOException e) {
                        Log.w(TAG, "Could not load image from assets: " + photoPath, e);
                        if (errorResId != 0) {
                            imageView.setImageResource(errorResId);
                        } else {
                            imageView.setImageDrawable(null);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading photo: " + photoPath, e);
            if (errorResId != 0) {
                imageView.setImageResource(errorResId);
            } else {
                imageView.setImageDrawable(null);
            }
        }
    }

    /**
     * Loads an image using Glide with proper error handling.
     */
    private static void loadWithGlide(Context context, ImageView imageView, Uri imageUri, 
                                     int placeholderResId, int errorResId) {
        try {
            com.bumptech.glide.RequestBuilder<Drawable> requestBuilder = Glide.with(context)
                    .load(imageUri);

            if (placeholderResId != 0) {
                requestBuilder = requestBuilder.placeholder(placeholderResId);
            }

            if (errorResId != 0) {
                requestBuilder = requestBuilder.error(errorResId);
            }

            requestBuilder
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, 
                                                   Target<Drawable> target, boolean isFirstResource) {
                            if (e != null) {
                                Log.e(TAG, "Glide load failed: " + imageUri, e);
                            }
                            return false; // Let Glide handle the error display
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, 
                                                      Target<Drawable> target, DataSource dataSource, 
                                                      boolean isFirstResource) {
                            Log.d(TAG, "Image loaded successfully: " + imageUri);
                            return false;
                        }
                    })
                    .into(imageView);
        } catch (Exception e) {
            Log.e(TAG, "Exception in Glide loading: " + imageUri, e);
            if (errorResId != 0) {
                imageView.setImageResource(errorResId);
            }
        }
    }

    /**
     * Gets the File object for a photo in the photos folder.
     * Tries multiple locations: app's external files, internal storage, root project folder, and assets.
     *
     * @param context The context
     * @param photoPath The photo filename or relative path
     * @return File object or null if not found
     */
    @Nullable
    private static File getPhotoFile(Context context, String photoPath) {
        try {
            // Remove leading slash if present
            String cleanPath = photoPath.startsWith("/") ? photoPath.substring(1) : photoPath;
            
            // Try external files directory (photos folder) - preferred location
            File externalFilesDir = context.getExternalFilesDir(null);
            if (externalFilesDir != null) {
                File externalPhotosDir = new File(externalFilesDir, PHOTOS_FOLDER);
                if (externalPhotosDir.exists()) {
                    File photoFile = new File(externalPhotosDir, cleanPath);
                    if (photoFile.exists() && photoFile.isFile()) {
                        return photoFile;
                    }
                }
            }

            // Try internal storage
            File internalPhotosDir = new File(context.getFilesDir(), PHOTOS_FOLDER);
            if (internalPhotosDir.exists()) {
                File photoFile = new File(internalPhotosDir, cleanPath);
                if (photoFile.exists() && photoFile.isFile()) {
                    return photoFile;
                }
            }

            // Try root project photos folder (for development/testing)
            // This looks for photos folder in the project root
            try {
                File externalDir = context.getExternalFilesDir(null);
                if (externalDir != null) {
                    // Navigate up to find project root photos folder
                    File current = externalDir;
                    for (int i = 0; i < 5 && current != null; i++) {
                        File photosDir = new File(current, PHOTOS_FOLDER);
                        if (photosDir.exists() && photosDir.isDirectory()) {
                            File photoFile = new File(photosDir, cleanPath);
                            if (photoFile.exists() && photoFile.isFile()) {
                                return photoFile;
                            }
                        }
                        current = current.getParentFile();
                    }
                }
            } catch (Exception e) {
                Log.d(TAG, "Could not access root photos folder", e);
            }

            // Try absolute path if provided
            if (photoPath.contains(File.separator) || photoPath.startsWith("/")) {
                File absoluteFile = new File(photoPath);
                if (absoluteFile.exists() && absoluteFile.isFile()) {
                    return absoluteFile;
                }
            }

        } catch (SecurityException e) {
            Log.e(TAG, "Security exception accessing photo file: " + photoPath, e);
        } catch (Exception e) {
            Log.e(TAG, "Error getting photo file: " + photoPath, e);
        }

        return null;
    }

    /**
     * Loads a photo with default placeholder and error handling.
     */
    public static void loadPhoto(Context context, ImageView imageView, @Nullable String photoPath) {
        loadPhoto(context, imageView, photoPath, 0, 0);
    }

    /**
     * Checks if a photo file exists.
     *
     * @param context The context
     * @param photoPath The photo path
     * @return true if photo exists, false otherwise
     */
    public static boolean photoExists(Context context, String photoPath) {
        if (photoPath == null || photoPath.trim().isEmpty()) {
            return false;
        }

        try {
            File photoFile = getPhotoFile(context, photoPath);
            return photoFile != null && photoFile.exists() && photoFile.isFile();
        } catch (Exception e) {
            Log.e(TAG, "Error checking photo existence: " + photoPath, e);
            return false;
        }
    }

    /**
     * Gets a list of available photos in the photos folder.
     *
     * @param context The context
     * @return Array of photo filenames, or empty array if none found
     */
    public static String[] getAvailablePhotos(Context context) {
        try {
            File externalPhotosDir = new File(context.getExternalFilesDir(null), PHOTOS_FOLDER);
            if (externalPhotosDir.exists() && externalPhotosDir.isDirectory()) {
                File[] files = externalPhotosDir.listFiles((dir, name) -> {
                    String lower = name.toLowerCase();
                    return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || 
                           lower.endsWith(".png") || lower.endsWith(".webp") ||
                           lower.endsWith(".gif");
                });
                if (files != null && files.length > 0) {
                    String[] photoNames = new String[files.length];
                    for (int i = 0; i < files.length; i++) {
                        photoNames[i] = files[i].getName();
                    }
                    return photoNames;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting available photos", e);
        }
        return new String[0];
    }
}

