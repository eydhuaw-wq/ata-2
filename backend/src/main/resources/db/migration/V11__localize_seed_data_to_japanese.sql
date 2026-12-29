UPDATE roles SET description = CASE name
    WHEN 'ADMIN' THEN 'システム管理者'
    WHEN 'CUSTOMER' THEN '顧客組織のユーザー'
    WHEN 'STAFF' THEN 'プロバイダー組織の従業員'
    WHEN 'COMPANY' THEN '依頼を受領・処理する会社'
    ELSE description
END;

UPDATE staff_categories SET name = '日本語' WHERE category_code = 'JAPANESE';
UPDATE staff_categories SET name = '技術' WHERE category_code = 'TECHNICAL';

UPDATE organizations SET
    name = '株式会社サンプル',
    department_contact = 'デザイン・広報部'
WHERE organization_type = 'CUSTOMER'
  AND (name IN ('Công ty ATA Việt Nam', 'ATA Demo Customer') OR email = 'ata-demo@ata-dtp.test');

UPDATE organizations SET
    name = 'DTP+株式会社',
    department_contact = '制作部'
WHERE organization_type = 'PROVIDER'
  AND (name IN ('DTP+ Việt Nam', 'DTP+ Demo Provider') OR email = 'dtp-demo@ata-dtp.test');

UPDATE users SET full_name = '田中 太郎'
WHERE email = 'admin.demo@ata-dtp.test';
UPDATE users SET full_name = '鈴木 健太'
WHERE email = 'company.demo@ata-dtp.test';
UPDATE users SET full_name = '佐藤 花子'
WHERE email = 'customer.demo@ata-dtp.test';
UPDATE users SET full_name = '高橋 美咲'
WHERE email = 'staff.jp.demo@ata-dtp.test';
UPDATE users SET full_name = '山田 翔'
WHERE email = 'staff.tech.demo@ata-dtp.test';

UPDATE work_requests SET
    title = '夏季キャンペーンのデザイン',
    project_name = '夏季キャンペーンのデザイン',
    description = '夏季キャンペーン向けのSNS画像、バナー、および広告資料を制作します。',
    work_content = '夏季キャンペーン向けのSNS画像、バナー、および広告資料を制作します。',
    business_division_name = '営業部'
WHERE title = 'Thiết kế chiến dịch mùa hè';

UPDATE work_requests SET
    title = '製品カタログのローカライズ',
    project_name = '製品カタログのローカライズ',
    description = 'カタログを日本語に翻訳し、日本市場向けの技術レイアウトを作成します。',
    work_content = 'カタログを日本語に翻訳し、日本市場向けの技術レイアウトを作成します。',
    business_division_name = '開発部'
WHERE title = 'Địa phương hóa catalogue sản phẩm';

UPDATE work_requests SET
    title = '会社案内資料のデザイン',
    project_name = '会社案内資料のデザイン',
    description = '会社の実績や強みを紹介する、ビジネス向けのプレゼンテーション資料を制作します。',
    work_content = '会社の実績や強みを紹介する、ビジネス向けのプレゼンテーション資料を制作します。',
    business_division_name = 'デザイン部'
WHERE title = 'Thiết kế hồ sơ năng lực công ty';

UPDATE notifications SET title = '新しい作業依頼'
WHERE title = 'Yêu cầu công việc mới';
UPDATE notifications SET title = '作業依頼のステータスが変更されました', message = '作業依頼のステータスが変更されました。'
WHERE title = 'Work request status changed';
UPDATE notifications SET title = '顧客が依頼を修正しました'
WHERE title = 'Khách hàng đã chỉnh sửa yêu cầu';
UPDATE notifications SET title = '顧客から連絡があります'
WHERE title = 'Khách hàng đã gửi trao đổi';
UPDATE notifications SET title = '会社から回答があります'
WHERE title = 'Công ty đã phản hồi';
UPDATE notifications SET
    title = '制作を開始しました：カタログのローカライズ',
    message = 'DTP+チームが依頼の処理を開始しました。'
WHERE title LIKE '%bắt đầu sản xuất%'
   OR title = '制作を開始しました：カタログのローカライズ';

UPDATE work_estimates SET notes = 'カタログローカライズの見積'
WHERE notes = 'Ước lượng dự án địa phương hóa catalogue';
UPDATE work_estimates SET notes = '会社案内資料の見積'
WHERE notes = 'Ước lượng dự án hồ sơ năng lực';

UPDATE work_status_history SET comment = '会社が依頼を受領しました'
WHERE comment = 'Công ty đã tiếp nhận yêu cầu';
UPDATE work_status_history SET comment = '制作を開始しました'
WHERE comment = 'Bắt đầu triển khai sản xuất';
UPDATE work_status_history SET comment = '顧客へ納品しました'
WHERE comment = 'Đã bàn giao sản phẩm cho khách hàng';

UPDATE time_entries SET description = '日本語訳を確認'
WHERE description = 'Kiểm tra bản dịch tiếng Nhật';
UPDATE time_entries SET description = '技術レイアウトを作成'
WHERE description = 'Chuẩn bị bố cục kỹ thuật';
UPDATE time_entries SET description = '会社案内資料を制作'
WHERE description = 'Sản xuất bản trình bày hồ sơ năng lực';

UPDATE deliverables SET
    name = '会社案内資料_final.pptx',
    description = 'デモ成果物です。実ファイルはシステムに保存されていません。'
WHERE name = 'Ho-so-nang-luc-cong-ty-final.pptx';

UPDATE work_hour_confirmations SET note = '初期作業時間を確定'
WHERE note = 'Xác nhận giờ làm ban đầu';
