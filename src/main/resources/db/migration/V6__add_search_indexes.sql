CREATE INDEX idx_donors_search ON donors (blood_group, city, active, available);
CREATE INDEX idx_requests_status ON emergency_requests (status, created_at);
CREATE INDEX idx_responses_donor ON donor_responses (donor_id);