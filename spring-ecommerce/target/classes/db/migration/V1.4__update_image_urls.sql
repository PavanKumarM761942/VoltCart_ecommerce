-- Update product image URLs to use remote images (so they load without local static files)
UPDATE product_images SET image_url = 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500' WHERE product_id = 1;
UPDATE product_images SET image_url = 'https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500' WHERE product_id = 2;
UPDATE product_images SET image_url = 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500' WHERE product_id = 3;
UPDATE product_images SET image_url = 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=500' WHERE product_id = 4;
UPDATE product_images SET image_url = 'https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=500' WHERE product_id = 5;
